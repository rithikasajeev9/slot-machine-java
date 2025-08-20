import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class SlotMachine extends JFrame {
    private int balance = 100;
    private int bet;
    private final String[] symbols = {"🍒", "🍉", "🍋", "🔔", "⭐"};
    private JLabel[] slotLabels = new JLabel[3];
    private JLabel balanceLabel;
    private JLabel resultLabel;
    private JTextField betField;
    private JButton spinButton;
    
    public SlotMachine() {
        setTitle("Java Slot Machine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        createWelcomePanel();
        createSlotsPanel();
        createControlPanel();
        createResultPanel();
        
        setVisible(true);
    }
    
    private void createWelcomePanel() {
        JPanel welcomePanel = new JPanel();
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        
        JLabel titleLabel = new JLabel("Welcome to Java Slots");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel symbolsLabel = new JLabel("Symbols: 🍒 🍉 🍋 🔔 ⭐");
        symbolsLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        symbolsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        welcomePanel.add(titleLabel);
        welcomePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        welcomePanel.add(symbolsLabel);
        
        add(welcomePanel, BorderLayout.NORTH);
    }
    
    private void createSlotsPanel() {
        JPanel slotsPanel = new JPanel();
        slotsPanel.setLayout(new GridLayout(1, 3, 10, 10));
        slotsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        for (int i = 0; i < 3; i++) {
            slotLabels[i] = new JLabel("❓", SwingConstants.CENTER);
            slotLabels[i].setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
            slotLabels[i].setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            slotLabels[i].setOpaque(true);
            slotLabels[i].setBackground(Color.WHITE);
            slotsPanel.add(slotLabels[i]);
        }
        
        add(slotsPanel, BorderLayout.CENTER);
    }
    
    private void createControlPanel() {
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new GridLayout(2, 2, 10, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        balanceLabel = new JLabel("Balance: $" + balance);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        JLabel betLabel = new JLabel("Your Bet:");
        betLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        
        betField = new JTextField("5");
        betField.setFont(new Font("Arial", Font.PLAIN, 14));
        
        spinButton = new JButton("SPIN");
        spinButton.setFont(new Font("Arial", Font.BOLD, 16));
        spinButton.setBackground(new Color(50, 150, 200));
        spinButton.setForeground(Color.WHITE);
        spinButton.addActionListener(new SpinButtonListener());
        
        controlPanel.add(balanceLabel);
        controlPanel.add(betLabel);
        controlPanel.add(betField);
        controlPanel.add(spinButton);
        
        add(controlPanel, BorderLayout.SOUTH);
    }
    
    private void createResultPanel() {
        JPanel resultPanel = new JPanel();
        resultPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        resultLabel = new JLabel("Place your bet and press SPIN!");
        resultLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        resultLabel.setForeground(new Color(50, 50, 150));
        
        resultPanel.add(resultLabel);
        
        add(resultPanel, BorderLayout.NORTH);
    }
    
    private class SpinButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                bet = Integer.parseInt(betField.getText());
                
                if (bet > balance) {
                    resultLabel.setText("INSUFFICIENT FUNDS");
                    resultLabel.setForeground(Color.RED);
                    return;
                } else if (bet <= 0) {
                    resultLabel.setText("Bet must be greater than 0");
                    resultLabel.setForeground(Color.RED);
                    return;
                }
                
                balance -= bet;
                balanceLabel.setText("Balance: $" + balance);
                
                spinButton.setEnabled(false);
                
                Timer spinTimer = new Timer(100, new ActionListener() {
                    int spinCount = 0;
                    final int totalSpins = 10;
                    Random random = new Random();
                    
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if (spinCount < totalSpins) {
                            for (int i = 0; i < 3; i++) {
                                slotLabels[i].setText(symbols[random.nextInt(symbols.length)]);
                            }
                            spinCount++;
                        } else {
                            ((Timer)e.getSource()).stop();
                            finishSpin();
                        }
                    }
                });
                
                spinTimer.start();
                
            } catch (NumberFormatException ex) {
                resultLabel.setText("Please enter a valid number for your bet");
                resultLabel.setForeground(Color.RED);
            }
        }
        
        private void finishSpin() {
            String[] result = spinRow();
            for (int i = 0; i < 3; i++) {
                slotLabels[i].setText(result[i]);
            }
            
            int payout = getPayout(result, bet);
            
            if (payout > 0) {
                balance += payout;
                resultLabel.setText("You won $" + payout + "!");
                resultLabel.setForeground(new Color(0, 150, 0));
            } else {
                resultLabel.setText("Sorry, you lost this round");
                resultLabel.setForeground(Color.RED);
            }
            
            balanceLabel.setText("Balance: $" + balance);
            
            if (balance <= 0) {
                resultLabel.setText("GAME OVER! You're out of money.");
                spinButton.setEnabled(false);
            } else {
                spinButton.setEnabled(true);
            }
        }
    }
    
    private String[] spinRow() {
        String[] row = new String[3];
        Random random = new Random();
        
        for (int i = 0; i < 3; i++) {
            row[i] = symbols[random.nextInt(symbols.length)];
        }
        
        return row;
    }
    
    private int getPayout(String[] row, int bet) {
        if (row[0].equals(row[1]) && row[1].equals(row[2])) {
            switch(row[0]) {
                case "🍒": return bet * 3;
                case "🍉": return bet * 4;
                case "🍋": return bet * 5;
                case "🔔": return bet * 10;
                case "⭐": return bet * 20;
                default: return 0;
            }
        } else if (row[0].equals(row[1])) {
            switch(row[0]) {
                case "🍒": return bet * 2;
                case "🍉": return bet * 3;
                case "🍋": return bet * 4;
                case "🔔": return bet * 5;
                case "⭐": return bet * 10;
                default: return 0;
            }
        } else if (row[1].equals(row[2])) {
            switch(row[1]) {
                case "🍒": return bet * 2;
                case "🍉": return bet * 3;
                case "🍋": return bet * 4;
                case "🔔": return bet * 5;
                case "⭐": return bet * 10;
                default: return 0;
            }
        }
        
        return 0;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SlotMachine();
            }
        });
    }
}
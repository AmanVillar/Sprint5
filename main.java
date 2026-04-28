package solitaire;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.IOException;

public class main extends JFrame implements gameListener {
	private final gameController controller;
	private final BoardPanel boardPanel;

	private JLabel statusLabel;
	private JLabel pegCountLabel;
	private JLabel replayLabel;
	private JSpinner sizeSpinner;
	private JComboBox<String> boardTypeCombo;
	private JRadioButton manualRadio;
	private JRadioButton autoplayRadio;
	private JCheckBox recordCheckbox;
	private JButton autoplayBtn;
	private JButton randomizeBtn;
	private JButton replayBtn;

	public main() {
		controller = new gameController();
		controller.setListener(this);
		boardPanel = new BoardPanel(controller);

		setTitle("Peg Solitaire");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);
		buildUI();
		pack();
		setLocationRelativeTo(null);
	}
	
	//ui
	private void buildUI() {
		JPanel root = new JPanel(new BorderLayout(8, 8));
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		root.setBackground(new Color(60, 45, 30));
		root.add(buildTopPanel(), BorderLayout.NORTH);
		root.add(boardPanel, BorderLayout.CENTER);
		root.add(buildBottomPanel(), BorderLayout.SOUTH);
		add(root);
	}
	
	private JPanel buildTopPanel() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
		panel.setOpaque(false);

		panel.add(styledLabel("Size:"));
		sizeSpinner = new JSpinner(new SpinnerNumberModel(7, 3, 15, 2));
		sizeSpinner.setPreferredSize(new Dimension(52, 26));
		panel.add(sizeSpinner);

		panel.add(styledLabel("Type:"));
		boardTypeCombo = new JComboBox<>(new String[] {"English", "Hexagon", "Diamond"});
		panel.add(boardTypeCombo);
		//game mode
		panel.add(styledLabel("Mode:"));
		manualRadio = new JRadioButton("Manual");
		autoplayRadio = new JRadioButton("Autoplay");
		manualRadio.setOpaque(false);
		autoplayRadio.setOpaque(false);
		manualRadio.setForeground(Color.WHITE);
		autoplayRadio.setForeground(Color.WHITE);
		manualRadio.setSelected(true);
		ButtonGroup modeGroup = new ButtonGroup();
		modeGroup.add(manualRadio);
		modeGroup.add(autoplayRadio);
		panel.add(manualRadio);
		panel.add(autoplayRadio);
		//record game checkbox
		recordCheckbox = new JCheckBox("Record game", true);
		recordCheckbox.setOpaque(false);
		recordCheckbox.setForeground(Color.WHITE);
		recordCheckbox.setFont(new Font("Arial", Font.PLAIN, 13));
		panel.add(recordCheckbox);

		JButton newGameBtn = new JButton("New Game");
		newGameBtn.setFont(new Font("Arial", Font.BOLD, 13));
		newGameBtn.addActionListener(e -> startNewGame());
		panel.add(newGameBtn);
		//play/pause (autoplay)
		autoplayBtn = new JButton("Play");
		autoplayBtn.setBackground(new Color(50, 150, 50));
		autoplayBtn.setForeground(Color.BLACK);
		autoplayBtn.setFont(new Font("Arial", Font.BOLD, 13));
		autoplayBtn.addActionListener(e -> toggleAutoplay());
		autoplayBtn.setEnabled(false);
		panel.add(autoplayBtn);
		//randomize
		randomizeBtn = new JButton("Randomize");
		randomizeBtn.setBackground(new Color(180, 100, 20));
		randomizeBtn.setForeground(Color.BLACK);
		randomizeBtn.setFont(new Font("Arial", Font.BOLD, 13));
		randomizeBtn.addActionListener(e -> controller.randomise());
		panel.add(randomizeBtn);
		//replay
		replayBtn = new JButton("Replay");
		replayBtn.setBackground(new Color(40, 100, 180));
		replayBtn.setForeground(Color.BLACK);
		replayBtn.setFont(new Font("Arial", Font.BOLD, 13));
		replayBtn.addActionListener(e -> handleReplay());
		panel.add(replayBtn);

		return panel;
	}

	private JPanel buildBottomPanel() {
		JPanel panel = new JPanel(new BorderLayout(6, 4));
		panel.setOpaque(false);

		statusLabel = new JLabel("Choose settings and click New Game.");
		pegCountLabel = new JLabel("Pegs: --");
		replayLabel = new JLabel("");

		statusLabel.setForeground(Color.WHITE);
		statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		pegCountLabel.setForeground(new Color(255, 220, 100));
		pegCountLabel.setFont(new Font("Arial", Font.BOLD, 13));
		replayLabel.setForeground(new Color(120, 200, 255));
		replayLabel.setFont(new Font("Arial", Font.BOLD, 12));

		JPanel eastPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		eastPanel.setOpaque(false);
		eastPanel.add(replayLabel);
		eastPanel.add(pegCountLabel);

		panel.add(statusLabel, BorderLayout.CENTER);
		panel.add(eastPanel, BorderLayout.EAST);
		return panel;
	}

	private JLabel styledLabel(String text) {
		JLabel lbl = new JLabel(text);
		lbl.setForeground(Color.WHITE);
		lbl.setFont(new Font("Arial", Font.PLAIN, 13));
		return lbl;
	}

	private void startNewGame() {
		controller.stopAutoplay();
		controller.cancelReplay();
		autoplayBtn.setText("Play");
		replayLabel.setText("");

		int size = (Integer) sizeSpinner.getValue();
		String type = (String) boardTypeCombo.getSelectedItem();
		gameMode mode = autoplayRadio.isSelected() ? gameMode.AUTOPLAY : gameMode.MANUAL;

		if ("Diamond".equals(type)) {
			JOptionPane.showMessageDialog(this, "Diamond board is not yet implemented.", "Not available",
					JOptionPane.INFORMATION_MESSAGE);
			boardTypeCombo.setSelectedIndex(0);
			return;
		}

		controller.setBoardSize(size);
		controller.setBoardType(BoardType.fromDisplayName(type));
		controller.setGameMode(mode);
		controller.newGame();

		controller.setRecordingEnabled(recordCheckbox.isSelected());

		boolean isAutoplay = (mode == gameMode.AUTOPLAY);
		autoplayBtn.setEnabled(isAutoplay);
		randomizeBtn.setEnabled(!isAutoplay);
		replayBtn.setEnabled(true);

		statusLabel.setText(isAutoplay ? "Autoplay ready. Press Play to start." : "New game started. Click a peg to select."
						+ (recordCheckbox.isSelected() ? "  Recording on" : "  Recording off"));

		boardPanel.revalidate();
		pack();
		setLocationRelativeTo(null);
	}

	private void toggleAutoplay() {
		if (controller.isGameOver())
			return;
		if (autoplayBtn.getText().equals("Play")) {
			controller.startAutoplay();
			autoplayBtn.setText("Pause");
		} else {
			controller.stopAutoplay();
			autoplayBtn.setText("Play");
		}
	}

	private void handleReplay() {
		if (controller.hasReplayLoaded()) {
			if (controller.isReplaying()) {
				controller.stopReplay();
				replayBtn.setText("Replay");
				statusLabel.setText("Replay paused. Click Replay to continue.");
			} else {
				controller.startReplay();
				replayBtn.setText("Pause");
				statusLabel.setText("Replaying...");
			}
			return;
		}
		
		//no replay loaded
		JFileChooser chooser = new JFileChooser(".");
		chooser.setDialogTitle("Select a game log file to replay");
		chooser.setFileFilter(new FileNameExtensionFilter("Game log files (*.txt)", "txt"));
		int result = chooser.showOpenDialog(this);
		if (result != JFileChooser.APPROVE_OPTION)
			return;

		String path = chooser.getSelectedFile().getAbsolutePath();
		try {
			controller.loadReplay(path);
			controller.startReplay();
			replayBtn.setText("Pause");
			autoplayBtn.setEnabled(false);
			randomizeBtn.setEnabled(false);
			replayLabel.setText("Step 0 / " + controller.getReplayTotal());
			statusLabel.setText("Replaying: " + chooser.getSelectedFile().getName());
			boardPanel.revalidate();
			pack();
			setLocationRelativeTo(null);
		} catch (IOException | IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, "Could not load replay file:\n" + ex.getMessage(), "Replay Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}
	//callbacks
	@Override
	public void onBoardChanged() {
		pegCountLabel.setText("Pegs: " + controller.getBoard().getPegCount());
		if (controller.isReplaying()) {
			statusLabel.setText("Replaying... pegs: " + controller.getBoard().getPegCount());
		} else if (controller.getGameMode() == gameMode.MANUAL) {
			if (controller.hasSelection()) {
				statusLabel.setText(String.format("Selected (%d,%d). Click a green cell to move.",
						controller.getSelectedRow(), controller.getSelectedCol()));
			} else {
				statusLabel.setText("Click a peg to select.");
			}
		} else {
			statusLabel.setText("Autoplay running... pegs: " + controller.getBoard().getPegCount());
		}
		boardPanel.repaint();
	}

	@Override
	public void onGameOver(int pegsLeft) {
		controller.stopAutoplay();
		controller.cancelReplay();
		autoplayBtn.setText("Play");
		replayBtn.setText("Replay");
		boardPanel.repaint();
		pegCountLabel.setText("Pegs: " + pegsLeft);

		String logMsg = recordCheckbox.isSelected() ? "\nGame log saved to: " + controller.getLastLogPath() : "";
		statusLabel.setText(
				"Game Over Pegs remaining: " + pegsLeft + (recordCheckbox.isSelected() ? "  |  Log save." : ""));
		replayLabel.setText("");

		JOptionPane.showMessageDialog(this, "Game Over\nPegs remaining: " + pegsLeft + logMsg, "Game Over",
				JOptionPane.INFORMATION_MESSAGE);
	}

	@Override
	public void onInvalidMove() {
		statusLabel.setText("Invalid move");
	}

	@Override
	public void onAutoplayStep() {
	}

	@Override
	public void onReplayStep(int current, int total) {
		replayLabel.setText("Step " + current + " / " + total);
		if (current >= total) {
			replayBtn.setText("Replay");
			autoplayBtn.setEnabled(false);
			randomizeBtn.setEnabled(false);
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new main().setVisible(true));
	}
}

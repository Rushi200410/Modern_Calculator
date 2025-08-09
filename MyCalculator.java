import java.awt.*;
import java.awt.event.*;

public class MyCalculator extends Frame {
    protected boolean setClear = true;
    protected double number, memValue;
    protected char op;

    private final String[] digitButtonText = {"7", "8", "9", "4", "5", "6", "1", "2", "3", "0", "+/-", "."};
    private final String[] operatorButtonText = {"/", "sqrt", "*", "%", "-", "1/X", "+", "="};
    private final String[] memoryButtonText = {"MC", "MR", "MS", "M+"};
    private final String[] specialButtonText = {"Backspc", "C", "CE"};

    private final MyDigitButton[] digitButton = new MyDigitButton[digitButtonText.length];
    private final MyOperatorButton[] operatorButton = new MyOperatorButton[operatorButtonText.length];
    private final MyMemoryButton[] memoryButton = new MyMemoryButton[memoryButtonText.length];
    private final MySpecialButton[] specialButton = new MySpecialButton[specialButtonText.length];

    protected final Label displayLabel = new Label("0", Label.RIGHT);
    protected final Label memLabel = new Label(" ", Label.RIGHT);

    private static final int FRAME_WIDTH = 325, FRAME_HEIGHT = 325;
    private static final int HEIGHT = 30, WIDTH = 30, H_SPACE = 10, V_SPACE = 10;
    private static final int TOPX = 30, TOPY = 50;

    public MyCalculator(String frameText) {
        super(frameText);
        setLayout(null);
        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        setResizable(false);

        int tempX = TOPX, y = TOPY;
        displayLabel.setBounds(tempX, y, 240, HEIGHT);
        displayLabel.setBackground(Color.BLUE);
        displayLabel.setForeground(Color.WHITE);
        add(displayLabel);

        memLabel.setBounds(TOPX, TOPY + HEIGHT + V_SPACE, WIDTH, HEIGHT);
        add(memLabel);

        setupButtons();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent ev) {
                System.exit(0);
            }
        });

        setVisible(true);
    }

    private void setupButtons() {
        int tempX = TOPX, y = TOPY + 2 * (HEIGHT + V_SPACE);
        for (int i = 0; i < memoryButton.length; i++) {
            memoryButton[i] = new MyMemoryButton(tempX, y, WIDTH, HEIGHT, memoryButtonText[i], this);
            memoryButton[i].setForeground(Color.RED);
            y += HEIGHT + V_SPACE;
        }

        tempX = TOPX + WIDTH + H_SPACE;
        y = TOPY + HEIGHT + V_SPACE;
        for (int i = 0; i < specialButton.length; i++) {
            specialButton[i] = new MySpecialButton(tempX, y, WIDTH * 2, HEIGHT, specialButtonText[i], this);
            specialButton[i].setForeground(Color.RED);
            tempX += 2 * WIDTH + H_SPACE;
        }

        int digitX = TOPX + WIDTH + H_SPACE;
        int digitY = TOPY + 2 * (HEIGHT + V_SPACE);
        tempX = digitX;
        y = digitY;
        for (int i = 0; i < digitButton.length; i++) {
            digitButton[i] = new MyDigitButton(tempX, y, WIDTH, HEIGHT, digitButtonText[i], this);
            digitButton[i].setForeground(Color.BLUE);
            tempX += WIDTH + H_SPACE;
            if ((i + 1) % 3 == 0) {
                tempX = digitX;
                y += HEIGHT + V_SPACE;
            }
        }

        int opsX = digitX + 2 * (WIDTH + H_SPACE) + H_SPACE;
        y = digitY;
        tempX = opsX;
        for (int i = 0; i < operatorButton.length; i++) {
            tempX += WIDTH + H_SPACE;
            operatorButton[i] = new MyOperatorButton(tempX, y, WIDTH, HEIGHT, operatorButtonText[i], this);
            operatorButton[i].setForeground(Color.RED);
            if ((i + 1) % 2 == 0) {
                tempX = opsX;
                y += HEIGHT + V_SPACE;
            }
        }
    }

    static String getFormattedText(double temp) {
        String resText = String.valueOf(temp);
        return resText.endsWith(".0") ? resText.substring(0, resText.length() - 2) : resText;
    }

    public static void main(String[] args) {
        new MyCalculator("Calculator");
    }
}

// Additional Classes

class MyDigitButton extends Button implements ActionListener {
    private final MyCalculator cl;

    MyDigitButton(int x, int y, int width, int height, String cap, MyCalculator clc) {
        super(cap);
        setBounds(x, y, width, height);
        this.cl = clc;
        this.cl.add(this);
        addActionListener(this);
    }

    public void actionPerformed(ActionEvent ev) {
        String tempText = getLabel();
        if (tempText.equals(".")) {
            if (cl.setClear) {
                cl.displayLabel.setText("0.");
                cl.setClear = false;
            } else if (!cl.displayLabel.getText().contains(".")) {
                cl.displayLabel.setText(cl.displayLabel.getText() + ".");
            }
            return;
        }
        cl.displayLabel.setText(cl.setClear ? tempText : cl.displayLabel.getText() + tempText);
        cl.setClear = false;
    }
}

class MyOperatorButton extends Button implements ActionListener {
    private final MyCalculator cl;

    MyOperatorButton(int x, int y, int width, int height, String cap, MyCalculator clc) {
        super(cap);
        setBounds(x, y, width, height);
        this.cl = clc;
        this.cl.add(this);
        addActionListener(this);
    }

    public void actionPerformed(ActionEvent ev) {
        String opText = getLabel();
        cl.setClear = true;
        double temp = Double.parseDouble(cl.displayLabel.getText());

        if (opText.equals("1/X")) {
            cl.displayLabel.setText(temp == 0 ? "Divide by 0." : MyCalculator.getFormattedText(1 / temp));
            return;
        }
        if (opText.equals("sqrt")) {
            cl.displayLabel.setText(temp < 0 ? "Invalid" : MyCalculator.getFormattedText(Math.sqrt(temp)));
            return;
        }
        cl.number = temp;
        cl.op = opText.charAt(0);
    }
}

class MyMemoryButton extends Button implements ActionListener {
    private final MyCalculator cl;

    MyMemoryButton(int x, int y, int width, int height, String cap, MyCalculator clc) {
        super(cap);
        setBounds(x, y, width, height);
        this.cl = clc;
        this.cl.add(this);
        addActionListener(this);
    }

    public void actionPerformed(ActionEvent ev) {
        String label = getLabel();
        if (label.equals("MC")) cl.memValue = 0;
        if (label.equals("MR")) cl.displayLabel.setText(MyCalculator.getFormattedText(cl.memValue));
        if (label.equals("M+")) cl.memValue += Double.parseDouble(cl.displayLabel.getText());
    }
}

class MySpecialButton extends Button implements ActionListener {
    private final MyCalculator cl;

    MySpecialButton(int x, int y, int width, int height, String cap, MyCalculator clc) {
        super(cap);
        setBounds(x, y, width, height);
        this.cl = clc;
        this.cl.add(this);
        addActionListener(this);
    }

    public void actionPerformed(ActionEvent ev) {
        if (getLabel().equals("C")) {
            cl.displayLabel.setText("0");
            cl.setClear = true;
        }
    }
}

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.JOptionPane;

class Stack {
    String data;
    Stack stack, top, next;

    Stack() {
        top = null;
    }

    void push(String A) {
        stack = new Stack();
        stack.data = A;
        if (top == null) {
            top = stack;
        } else {
            stack.next = top;
            top = stack;
        }
    }

    String pop() {
        if (isEmpty()) {
            return null;
        } else {
            String poppedData = top.data;
            top = top.next;
            return poppedData;
        }
    }

    boolean isEmpty() {
        if (top == null) {
            return true;
        } else {
            return false;
        }
    }
}

class Gui extends JFrame {
    JLabel l1 = new JLabel("ENTER TEXT");
    JTextField t1 = new JTextField();
    JTextField t2 = new JTextField();
    JButton b1 = new JButton("Undo");
    JButton b2 = new JButton("Redo");
    JButton b3 = new JButton("Display");
    JButton b4 = new JButton("Exit");
    GridLayout g = new GridLayout(7, 1);

    Stack undo = new Stack();
    Stack redo = new Stack();

    Gui() {
        setTitle("Undo/Redo Stack Demo");
        setSize(500, 300);
        setLayout(g);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.add(l1);
        this.add(t1);
        this.add(b3);
        this.add(t2);
        this.add(b1);
        this.add(b2);
        this.add(b4);

        // ActionListener for t1: when Enter is pressed, split input by spaces and push each word
        t1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String input = t1.getText().trim();
                if (!input.isEmpty()) {
                    // Split by spaces (one or more spaces)
                    String[] words = input.split("\\s+");
                    // Push each word onto undo stack (preserving order: first word becomes bottom, last word becomes top)
                    for (String word : words) {
                        undo.push(word);
                    }
                    // Show the last word (top of stack) in t2
                    t2.setText(words[words.length - 1]);
                    t1.setText(""); // clear input field
                }
            }
        });

        this.setVisible(true);

        ButtonListener listener = new ButtonListener(this);
        b1.addMouseListener(listener);
        b2.addMouseListener(listener);
        b3.addMouseListener(listener);
        b4.addMouseListener(listener);
    }

    class ButtonListener extends MouseAdapter {
        private Gui a;

        ButtonListener(Gui g) {
            a = g;
        }

        public void mouseClicked(MouseEvent e) {
            if (e.getSource() == a.b1) {
                // UNDO: pop from undo, push to redo, then show new top in t1 and t2
                String poppedString = a.undo.pop();
                if (poppedString == null) {
                    JOptionPane.showMessageDialog(a, "Nothing to undo!");
                } else {
                    a.redo.push(poppedString);
                    // Show new top of undo (if any) in t1 and t2
                    if (a.undo.isEmpty()) {
                        a.t1.setText("");
                        a.t2.setText("");
                    } else {
                        // Get new top without peek() by popping and pushing back
                        String newTop = a.undo.pop();
                        a.undo.push(newTop);
                        a.t1.setText(newTop);
                        a.t2.setText(newTop);
                    }
                }
            } else if (e.getSource() == a.b2) {
                // REDO: pop from redo, push to undo, show that text in t1 and t2
                String poppedString = a.redo.pop();
                if (poppedString == null) {
                    JOptionPane.showMessageDialog(a, "Nothing to redo!");
                } else {
                    a.undo.push(poppedString);
                    a.t1.setText(poppedString);
                    a.t2.setText(poppedString);
                }
            } else if (e.getSource() == a.b3) {
                // DISPLAY: pop all items from undo stack and show them in t2 (oldest first)
                StringBuilder all = new StringBuilder();
                while (!a.undo.isEmpty()) {
                    String item = a.undo.pop();
                    all.insert(0, item + (all.length() > 0 ? "\n" : ""));
                }
                if (all.length() == 0) {
                    JOptionPane.showMessageDialog(a, "Undo stack is empty!");
                    a.t2.setText("");
                } else {
                    a.t2.setText(all.toString());
                }
                a.t1.setText("");
            } else {
                // EXIT
                System.exit(0);
            }
        }
    }
}

class MainclassAssignment2 {
    public static void main(String[] args) {
        new Gui();
    }
}


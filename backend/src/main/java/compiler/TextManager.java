package compiler;

public class TextManager {

    private String text;
    private int position;

    public TextManager(String input) {
        this.text = input;
        this.position = 0;
    }

    public boolean isAtEnd() {
        return (position > text.length()-1);
    }

    public boolean isLastCharacter() {
            return (position == text.length()-1);
    }
    public char peekCharacter() {
        char charAtPosition = text.charAt(position);
        return charAtPosition;
    }

    public char peekCharacter(int distance) {
        char charAtPosition = text.charAt(position + distance); // add to get distance ahead of current position
        return charAtPosition;
    }

    public char getCharacter() {
        char charAtPosition = text.charAt(position);
        position++;
        return charAtPosition;
    }
}

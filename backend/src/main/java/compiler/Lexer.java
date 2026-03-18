package compiler;

import java.util.*;

public class Lexer {

    private TextManager text;
    private HashMap<String, Token.TokenTypes> punctuations;
    private HashMap<String, Token.TokenTypes> keywords;
    private Stack<Integer> indents;
    private int lineNumber = 1;
    private int characterPosition = 0;

    public Lexer(String input) {
        text = new TextManager(input);
        punctuations = new HashMap<>();
        keywords = new HashMap<>();
        indents = new Stack<>();

        //initialize stack to 0
        indents.push(0);

        //punctuations hashmap
        punctuations.put("(", Token.TokenTypes.LPAREN);
        punctuations.put(")", Token.TokenTypes.RPAREN);
        punctuations.put(":", Token.TokenTypes.COLON);
        punctuations.put(",", Token.TokenTypes.COMMA);
        punctuations.put(".", Token.TokenTypes.DOT);
        punctuations.put("+", Token.TokenTypes.PLUS);
        punctuations.put("-", Token.TokenTypes.MINUS);
        punctuations.put("*", Token.TokenTypes.TIMES);
        punctuations.put("/", Token.TokenTypes.DIVIDE);
        punctuations.put("%", Token.TokenTypes.MODULO);
        punctuations.put("\n", Token.TokenTypes.NEWLINE);
        punctuations.put("=", Token.TokenTypes.ASSIGN);
        punctuations.put("==", Token.TokenTypes.EQUAL);
        punctuations.put(">", Token.TokenTypes.GREATERTHAN);
        punctuations.put(">=", Token.TokenTypes.GREATERTHANEQUAL);
        punctuations.put("<", Token.TokenTypes.LESSTHAN);
        punctuations.put("<=", Token.TokenTypes.LESSTHANEQUAL);
        punctuations.put("!=", Token.TokenTypes.NOTEQUAL);

        //keywords hash map
        keywords.put("accessor", Token.TokenTypes.ACCESSOR);
        keywords.put("class", Token.TokenTypes.CLASS);
        keywords.put("mutator", Token.TokenTypes.MUTATOR);
        keywords.put("implements", Token.TokenTypes.IMPLEMENTS);
        keywords.put("interface", Token.TokenTypes.INTERFACE);
        keywords.put("loop", Token.TokenTypes.LOOP);
        keywords.put("if", Token.TokenTypes.IF);
        keywords.put("else", Token.TokenTypes.ELSE);
        keywords.put("true", Token.TokenTypes.TRUE);
        keywords.put("false", Token.TokenTypes.FALSE);
        keywords.put("new", Token.TokenTypes.NEW);
        keywords.put("private", Token.TokenTypes.PRIVATE);
        keywords.put("shared", Token.TokenTypes.SHARED);
        keywords.put("construct", Token.TokenTypes.CONSTRUCT);
        keywords.put("&&", Token.TokenTypes.AND);
        keywords.put("||", Token.TokenTypes.OR);
        keywords.put("!", Token.TokenTypes.NOT);
    }

    /**
     * Parses letters only, checks for keywords
     * @return token of formed word
     */
    private Token parseWord() {
        StringBuilder currentWord = new StringBuilder();
        while(!text.isAtEnd() && Character.isLetter(text.peekCharacter())){
            char C = text.getCharacter();
                characterPosition++;
                currentWord.append(C);
            }
        if(keywords.containsKey(currentWord.toString())){
            return new Token(keywords.get(currentWord.toString()), lineNumber, characterPosition);
        }
        return new Token(Token.TokenTypes.WORD,lineNumber,characterPosition, currentWord.toString());
    }

    /**
     * Parses numbers only
     * @return token of formed number
     */
    private Token parseNumber() {
        StringBuilder currentWord = new StringBuilder();
        boolean usedDecimal = false;
        while(!text.isAtEnd() && (Character.isDigit(text.peekCharacter()) || text.peekCharacter() == '.')){
            if(text.peekCharacter() == '.'){
                if(usedDecimal){ // exit and return # if decimal already used
                    return  (new Token(Token.TokenTypes.NUMBER,lineNumber,characterPosition, currentWord.toString()));
                }
                if( text.isLastCharacter() || !Character.isDigit(text.peekCharacter(1))){ //if it's the last character then exit loop
                    break;
                }
                usedDecimal = true;
            }
            currentWord.append(text.getCharacter());//parse chars while conditions met
            characterPosition++;
        }
        return new Token(Token.TokenTypes.NUMBER,lineNumber,characterPosition, currentWord.toString());
    }

    /**
     * Parses punctuation, checks for boolean keywords as well
     * @return token of formed punctuation symbol
     * @throws SyntaxErrorException
     */
    private Token parsePunctuation() throws SyntaxErrorException {
        StringBuilder currentWord = new StringBuilder();

        while(!text.isAtEnd() && (!Character.isLetter(text.peekCharacter()) && !Character.isDigit(text.peekCharacter()))) {
            char C = text.getCharacter();//first symbol
            currentWord.append(C);
            characterPosition++;
            if(!text.isAtEnd()){//only check first symbol id not at end of input
                String C1 =  currentWord.toString() + text.peekCharacter();//formed 2 char symbol
                if(punctuations.containsKey(C1)){
                    consumeChar();
                    return new Token(punctuations.get(C1),lineNumber,characterPosition);
                }
                else if(keywords.containsKey(C1)){//check if boolean keyword
                    consumeChar();
                    return new Token(keywords.get(C1),lineNumber,characterPosition);
                }
            }
            if(C == ('\n')){
                lineNumber++;
                characterPosition = 0;
            }
            if(punctuations.containsKey(currentWord.toString())){//check first symbol if two symbol not found
                return new Token(punctuations.get(currentWord.toString()),lineNumber,characterPosition, currentWord.toString());
            }
            else if(keywords.containsKey(currentWord.toString())){//if is !(not) boolean key
                return new Token(keywords.get(currentWord.toString()),lineNumber,characterPosition, currentWord.toString());
            }
            else {
                throw new SyntaxErrorException("invalid character", lineNumber, characterPosition);
            }

        }
        return null;
    }

    /**
     * Parses strings only
     * @return comp.compiler.Token of formed string
     * @throws SyntaxErrorException
     */
    private Token parseQuotedString() throws SyntaxErrorException {
        StringBuilder currentWord = new StringBuilder();
        //if string is started at the end of input
        if(text.isLastCharacter()){
            throw new SyntaxErrorException("String Error", lineNumber, characterPosition);
        }
        consumeChar();//consume \" symbol
        while(text.peekCharacter() != '\"'){
            if(text.isLastCharacter()){//if there is no closing string
                throw new SyntaxErrorException("String Error", lineNumber, characterPosition);
            }
            if(text.peekCharacter() == ('\n')){
                currentWord.append(text.getCharacter());
                lineNumber++;
                characterPosition = 0;
            }
            currentWord.append(text.getCharacter());
            characterPosition++;
        }
        text.getCharacter();//consume ending \" symbol
        return new Token(Token.TokenTypes.QUOTEDSTRING,lineNumber,characterPosition, currentWord.toString());
    }

    /**
     * Parses Chars only
     * @return token of formed Char
     * @throws SyntaxErrorException
     */
    private Token parseChar() throws SyntaxErrorException {
        if(text.isLastCharacter()){
            throw new SyntaxErrorException("Char Error", lineNumber, characterPosition);
        }
        text.getCharacter();//consume \'
        String character = String.valueOf(text.getCharacter());
        characterPosition++;
        if(text.isAtEnd() || text.peekCharacter() != '\''){
            throw new SyntaxErrorException("Char Error", lineNumber, characterPosition);
        }
        text.getCharacter();//consume \'
         return (new Token(Token.TokenTypes.QUOTEDCHARACTER, lineNumber, characterPosition, character));
    }


    /**
     * Parses comments only, does not create token
     * @throws SyntaxErrorException
     */
    private void parseComments() throws SyntaxErrorException {
        consumeChar();//consume { symbol
        //tracks number of embedded comments
        Stack<Integer> comments = new Stack<>();
        comments.push(1);
        while(!comments.isEmpty()){
            if(text.isAtEnd()){
                throw new SyntaxErrorException("comments Error", lineNumber, characterPosition);
            }
            char C = text.peekCharacter();
            if(C == '}'){
                comments.pop();
                consumeChar();
            }
            else if(C == '{'){
                comments.push(1);
                consumeChar();
            }
            else if(C == ('\n')){
                text.getCharacter();
                lineNumber++;
                characterPosition = 0;
            }else {
                consumeChar();//consume each valid character
            }
        }
    }

    /**
     * Parses Indentation only
     * @return Indent or Dedent token
     * @throws SyntaxErrorException
     */
    private List<Token> parseIndents() throws SyntaxErrorException {
        int count = countIndent();
        List<Token> indentNums = new ArrayList<>();//to handel multiple consecutive indent tokens
        //if indent is not 4 spaces
        if(count%4 != 0){
            throw new SyntaxErrorException("Indentation error", lineNumber, characterPosition);
        }
        int indentLevel = count/4;
        int previous = indents.peek();
            //if the indent is greater than the previous line create token and add to stack
            if (indentLevel > previous) {
                while(indentLevel > previous) {
                    previous++;
                    indents.push(previous);
                    indentNums.add(new Token(Token.TokenTypes.INDENT, lineNumber, characterPosition));

                }
            }//if indent is less than previous line create dedent token and remove from stack
            else if (indentLevel < indents.peek()) {
                while(indentLevel < previous) {
                    indents.pop();
                    indentNums.add(new Token(Token.TokenTypes.DEDENT, lineNumber, 0));
                    previous--;
                }
            }
        return indentNums;
    }

    /**
     * Counts numbers of indents
     * @return # of indents
     */
    private int countIndent(){
        int count =0;
        while(text.peekCharacter() == ' ' || text.peekCharacter() == '\t'){
            if(text.peekCharacter() == '\t'){
                text.getCharacter();
                characterPosition +=4;
                count += 4;
            }
            else if(text.peekCharacter() == ' ') {
                text.getCharacter();
                characterPosition++;
                count++;
            }
            if(text.isAtEnd()){
                break;
            }
        }
        return count;
    }

    /**
     * Consumes character and increments column Number
     */
    private void consumeChar(){
        text.getCharacter();
        characterPosition++;
    }

    /**
     * Uses text manager to lex through each character and Tokenize using the appropriate method
     * @return  list of all valid found tokens
     * @throws SyntaxErrorException
     */
    public List<Token> Lex() throws SyntaxErrorException {
        var retVal = new LinkedList<Token>();
        while (!text.isAtEnd()) {
            char C = text.peekCharacter();

            if (characterPosition == 0) {
                if(C != '\n' ) {//to avoid unwanted dedent if multiple newlines
                    List<Token> indents = parseIndents();
                    // Only add tokens if indents or dedents were actually generated
                    if (!indents.isEmpty()) {
                        retVal.addAll(indents);
                    }
                }
                if(text.isAtEnd()) {
                    break;}
                else{
                    C = text.peekCharacter();
                }
            }
            if(C == ' '){
                consumeChar();
            }
            else if(C == '\r'){
                consumeChar();
            }
            else if(C == '\t'){
                consumeChar();
            }
            else if (Character.isLetter(C)) {
                retVal.add(parseWord());
            }
            else if (Character.isDigit(C)) {
                retVal.add(parseNumber());
            }
            else if (C == '.'){
                if( text.isLastCharacter()){
                    retVal.add(parsePunctuation());
                    break;
                }
                 char next = text.peekCharacter(1);
                 if(Character.isDigit(next)){
                    retVal.add(parseNumber());
                }
                 else{
                    retVal.add(parsePunctuation());
                }
            }
            else if(C == '{'){
                parseComments();
            }
            else if(C == '\''){
                retVal.add(parseChar());
            }
            else if(C == '\"'){
                retVal.add(parseQuotedString());
            }
            else{
                retVal.add(parsePunctuation());
            }
        }
        //return remaining dedent tokens
        while(indents.size() > 1){
            retVal.add(new Token(Token.TokenTypes.DEDENT, lineNumber, 0));
            indents.pop();
        }
        return retVal;
    }
}



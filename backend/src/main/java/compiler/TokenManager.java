package compiler;

import java.util.List;
import java.util.Optional;

public class TokenManager {
    private List<Token> tokens;
    public TokenManager(List<Token> tokens) {
        this.tokens = tokens;
    }

    public boolean done() {
        return tokens.isEmpty();
    }

    public Optional<Token> matchAndRemove(Token.TokenTypes t) {
        if(done()) {
            return Optional.empty();
        } else if(tokens.getFirst().getType() == t){
            return Optional.of(tokens.removeFirst());
        }
        return Optional.empty();
    }

    public Optional<Token> peek(int i) {
        if(i >= tokens.size()) {
            return Optional.empty();
        } else {
            return Optional.of(tokens.get(i));
        }
    }

    public boolean nextTwoTokensMatch(Token.TokenTypes first, Token.TokenTypes second){
        if(tokens.size() < 2){
            return false;
        }
        return tokens.getFirst().getType() == first && tokens.get(1).getType() == second;
    }

    public int getCurrentLine(){
        return tokens.getFirst().getLineNumber();
    }

    public int getCurrentColumnNumber(){
        return tokens.getFirst().getColumnNumber();
    }


}

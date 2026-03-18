package compiler;

import compiler.AST.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Parser {
    private TokenManager tokenManager;
    private TranNode root;

    /**
     * Constructor for @Parse
     * @param top
     * @param tokens
     */
    public Parser(TranNode top, List<Token> tokens) {
        this.root = top;
        this.tokenManager = new TokenManager(tokens);
    }
    /**
     * Checks if newline is present, and parses all consecutive
     * @throws SyntaxErrorException
     */
    private void requireNewline() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty()){
            throw new SyntaxErrorException("newline must follow",tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        while (!tokenManager.done() && tokenManager.peek(0).get().getType() == Token.TokenTypes.NEWLINE) {
            tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE);
        }
    }
    /**
     * parses all indents
     */
    private void parseIndents() {
            while (!tokenManager.done()) {
                if (tokenManager.matchAndRemove(Token.TokenTypes.INDENT).isEmpty()) {
                    break;
                }
            }
    }

    /**
     * parses parameters
     * @throws SyntaxErrorException
     */
    private void parseParameters() throws SyntaxErrorException {
            if (tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()) {
                if (tokenManager.peek(0).get().getType() !=Token.TokenTypes.WORD) {
                    throw new SyntaxErrorException("variable must follow comma", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
                }
            } else if (tokenManager.peek(0).get().getType() !=Token.TokenTypes.RPAREN) {
                throw new SyntaxErrorException("must have comma or )", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }
    }

    /**
     * parses where colon might be required
     * @throws SyntaxErrorException
     */
    private void requireColon() throws SyntaxErrorException {
        // Check for colon handling
        if (tokenManager.peek(0).get().getType() == Token.TokenTypes.COLON) {
            tokenManager.matchAndRemove(Token.TokenTypes.COLON);
            if (tokenManager.peek(0).get().getType() != Token.TokenTypes.WORD) {
                throw new SyntaxErrorException("return must follow colon", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }
        } else if (tokenManager.peek(0).get().getType() != Token.TokenTypes.DEDENT && tokenManager.peek(0).get().getType() != Token.TokenTypes.NEWLINE) {
            throw new SyntaxErrorException("method must have colon", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
    }

    /**
     * parses where comma might be required
     * @throws SyntaxErrorException
     */
    private void requireComma() throws SyntaxErrorException{
        if (tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()) {
            if (tokenManager.peek(0).get().getType() !=Token.TokenTypes.WORD) {
                throw new SyntaxErrorException("variable must follow comma", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }
        } else if (tokenManager.peek(0).get().getType() != Token.TokenTypes.DEDENT && tokenManager.peek(0).get().getType() != Token.TokenTypes.NEWLINE) {
            throw new SyntaxErrorException("must have comma or newline", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
    }

    /**
     * Parses a variable decleration
     * @return Variable decleration node
     * @throws SyntaxErrorException
     */
    private VariableDeclarationNode parseVariableDecleration() throws SyntaxErrorException {
        VariableDeclarationNode var = new VariableDeclarationNode();
        Optional<Token> paramType = tokenManager.matchAndRemove(Token.TokenTypes.WORD);//store type for vars
        if (paramType.isEmpty()) {
            throw new SyntaxErrorException("variable must have type", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        var.type = paramType.get().getValue();
        Optional<Token> paramName = tokenManager.matchAndRemove(Token.TokenTypes.WORD);//store name for vars
        if (paramName.isEmpty()) {
            throw new SyntaxErrorException("variable must have name", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        var.name = paramName.get().getValue();
        return var;
    }

    /**
     * Parses interfaces
     * @return InterfaceNode
     * @throws SyntaxErrorException
     */
    private Optional<List<InterfaceNode>> parseInterface() throws SyntaxErrorException {
        List<InterfaceNode> interfaces = new ArrayList<>();
        if(tokenManager.matchAndRemove(Token.TokenTypes.INTERFACE).isEmpty()) {
            return Optional.empty();
        }
        Optional<Token> interfaceName = tokenManager.matchAndRemove(Token.TokenTypes.WORD);//store name for interfaceNode decl.
        if(interfaceName.isEmpty()) {
            throw new SyntaxErrorException("interface must have name",tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        requireNewline();
        if(tokenManager.matchAndRemove(Token.TokenTypes.INDENT).isEmpty()) {
            throw new SyntaxErrorException("indent must follow interface declaration",tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        parseIndents();//if multiple indents
        InterfaceNode intfNode = new InterfaceNode();
        intfNode.name = interfaceName.get().getValue(); //name of interface
        //make sure not an empty interface
        if(tokenManager.done()){
            throw new SyntaxErrorException("cannot have empty interface",tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        //loop until all methods have been parsed
        while(!tokenManager.done()) {
            // Check for dedent and newlines token before processing methods
            while(!tokenManager.done()){
                if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()) {
                    break;
                }
            }
            if (tokenManager.done()) {
                break;  // End parsing methods at end
            }
            if(tokenManager.peek(0).get().getType() == Token.TokenTypes.NEWLINE) {
                requireNewline();
            }
            if (tokenManager.done()) {
                break;  // End parsing methods at end
            }
            if(tokenManager.peek(0).get().getType() == Token.TokenTypes.INTERFACE || tokenManager.peek(0).get().getType() == Token.TokenTypes.CLASS ) {
                break;
            }
            MethodHeaderNode m = new MethodHeaderNode(); // store all method headers
            VariableDeclarationNode var = new VariableDeclarationNode(); // store variables of method headers

            Optional<Token> methodName = tokenManager.matchAndRemove(Token.TokenTypes.WORD);//store name for methodNode decl.
            if (methodName.isEmpty()) {
                throw new SyntaxErrorException("method must have name", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }
            m.name = methodName.get().getValue();
            if (tokenManager.matchAndRemove(Token.TokenTypes.LPAREN).isEmpty()) {
                throw new SyntaxErrorException("must have (", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }
            //loop until all parameters are parsed.
            while (tokenManager.matchAndRemove(Token.TokenTypes.RPAREN).isEmpty()) {
                m.parameters.add(parseVariableDecleration());
                parseParameters();
            }
            parseIndents();//if multiple between methods
            // Check for colon handling
            requireColon();
            //loop until all return elms are parsed
            while (tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty() && tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty() && !tokenManager.done()) {
                m.returns.add(parseVariableDecleration());
                requireComma();
            }
            //if there are more methods, parse all newlines, and all indents and dedents.
            if(!tokenManager.done() && tokenManager.peek(0).get().getType() == Token.TokenTypes.NEWLINE) {
                requireNewline();
            }
            parseIndents();
            intfNode.methods.add(m);
        }
        interfaces.add(intfNode);

        return Optional.of(interfaces);
    }

    /**
     * Parses Class Constructors
     * @return Condtructor Node
     * @throws SyntaxErrorException
     */
    private Optional<ConstructorNode> parseConstructor() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.CONSTRUCT).isEmpty()) {
            return Optional.empty();
        }
        if(tokenManager.matchAndRemove(Token.TokenTypes.LPAREN).isEmpty()) {
            throw new SyntaxErrorException("must have (", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        ConstructorNode constructorNode = new ConstructorNode();
            while (tokenManager.matchAndRemove(Token.TokenTypes.RPAREN).isEmpty()) {
                constructorNode.parameters.add(parseVariableDecleration());
                parseParameters();
            }
        if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()) {
            requireNewline();//checks if the constructor wasn't last token before dedent
        }
        if(!tokenManager.done() && tokenManager.peek(0).get().getType() != Token.TokenTypes.INDENT) {
            return Optional.of(constructorNode); // if no ident after onstruct decleration, then there are cant be vars or statements
        }
        parseIndents();//if multiple indents
        //parse locals
        while(tokenManager.nextTwoTokensMatch(Token.TokenTypes.WORD, Token.TokenTypes.WORD)) {
            parseIndents();
            constructorNode.locals.add(parseVariableDecleration());
            if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()) {//checks if the constructor wasn't last token before dedent
                requireNewline();
            }
        }
        //check for statements
        if(!tokenManager.done() && tokenManager.peek(0).get().getType() != Token.TokenTypes.DEDENT) {
            constructorNode.statements.addAll(statements());
        }
        return Optional.of(constructorNode);
    }

    /**
     * Parses Class Members
     * @return Member Node
     * @throws SyntaxErrorException
     */
    private Optional<MemberNode> parseMember() throws SyntaxErrorException {
        MemberNode memberNode = new MemberNode();
        memberNode.declaration = parseVariableDecleration();
        //check for accessors
        if(tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isPresent() && tokenManager.matchAndRemove(Token.TokenTypes.INDENT).isPresent()) {
            parseIndents();//if multiple
            if(tokenManager.matchAndRemove(Token.TokenTypes.ACCESSOR).isPresent()) {
                if(tokenManager.matchAndRemove(Token.TokenTypes.COLON).isEmpty()) {
                    throw new SyntaxErrorException("must have colon", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
                }
                memberNode.accessor.get().add(statements().getFirst());
                if(!tokenManager.done() && tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()) {
                requireNewline();
                tokenManager.matchAndRemove(Token.TokenTypes.DEDENT);}
            }
            if(tokenManager.matchAndRemove(Token.TokenTypes.MUTATOR).isPresent()) {
                if(tokenManager.matchAndRemove(Token.TokenTypes.COLON).isEmpty()) {
                    throw new SyntaxErrorException("must have colon", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
                }
                memberNode.mutator.get().add(statements().getFirst());
                if(!tokenManager.done() && tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()){
                    requireNewline();
                    tokenManager.matchAndRemove(Token.TokenTypes.DEDENT);}
            }
        }
        return Optional.of(memberNode);
    }

    /**
     * parses if statements
     * @return if Node
     * @throws SyntaxErrorException
     */
    //If = "if" BoolExp NEWLINE Statements ["else" NEWLINE (Statement | Statements)]
    private Optional<StatementNode> parseIfNode() throws SyntaxErrorException{
        IfNode ifNode = new IfNode();
        if(tokenManager.matchAndRemove(Token.TokenTypes.IF).isEmpty()) {
            return Optional.of(ifNode);
        }
        ifNode.condition = BoolExpTerm().get();
        requireNewline();
        parseIndents();
        ifNode.statements = new ArrayList<>();
        ifNode.statements.addAll(statements());
        ElseNode elseNode = new ElseNode();
        elseNode.statements = new ArrayList<>();
        if(tokenManager.matchAndRemove(Token.TokenTypes.ELSE).isPresent()) {
            requireNewline();
            parseIndents();
            elseNode.statements.addAll(statements());
            ifNode.elseStatement = Optional.of(elseNode);
        }else{
            ifNode.elseStatement = Optional.empty();
        }
        return Optional.of(ifNode);
    }

    /**
     * parses loop statements
     * @return loop Node
     * @throws SyntaxErrorException
     */
    private Optional<StatementNode> parseLoop() throws SyntaxErrorException {
        LoopNode loopNode = new LoopNode();
        if(tokenManager.matchAndRemove(Token.TokenTypes.LOOP).isEmpty()) {
            return Optional.of(loopNode);
        }
        if((tokenManager.peek(0).get().getType() == Token.TokenTypes.WORD) && tokenManager.peek(1).get().getType() == Token.TokenTypes.ASSIGN) {
            loopNode.assignment = parseVariableReference();
            tokenManager.matchAndRemove(Token.TokenTypes.ASSIGN);
        }else{
            loopNode.assignment = Optional.empty();
        }
        loopNode.expression = BoolExpTerm().get();
        requireNewline();
        parseIndents();
        loopNode.statements = new ArrayList<>();
        loopNode.statements.addAll(statements());
        return Optional.of(loopNode);
    }

    /**
     * parses an assignment expression
     * @return Assignment Node
     * @throws SyntaxErrorException
     */
    //VariableReference "=" Expression
    private Optional<StatementNode> parseAssignment() throws SyntaxErrorException {
        AssignmentNode assignmentNode = new AssignmentNode();
        VariableReferenceNode variableReferenceNode = parseVariableReference().get();
        if(tokenManager.matchAndRemove(Token.TokenTypes.ASSIGN).isEmpty()) {
            throw new SyntaxErrorException("assignment must have '='", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        Optional<MethodCallExpressionNode> methodCallExpressionNode = methodCallExpression();
        if(methodCallExpressionNode.isEmpty()){
            assignmentNode.target = variableReferenceNode;
            assignmentNode.expression = parseExpression().get();
            return Optional.of(assignmentNode);
        }
        else{
            MethodCallStatementNode methodCallNode = new MethodCallStatementNode();
            methodCallNode.returnValues.add(variableReferenceNode);
            methodCallNode.objectName = methodCallExpressionNode.get().objectName;
            methodCallNode.methodName = methodCallExpressionNode.get().methodName;
            methodCallNode.parameters = methodCallExpressionNode.get().parameters;
            return Optional.of(methodCallNode);
        }
    }

    /**
     * parses a variable reference
     * @return variableReference node
     * @throws SyntaxErrorException
     */
    private Optional<VariableReferenceNode> parseVariableReference() throws SyntaxErrorException {
        VariableReferenceNode variableReferenceNode = new VariableReferenceNode();
        Optional<Token> name = tokenManager.matchAndRemove(Token.TokenTypes.WORD);
        if(name.isEmpty()) {
            throw new SyntaxErrorException("variable reference must have name", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        variableReferenceNode.name = name.get().getValue();
        return Optional.of(variableReferenceNode);
    }

    /**
     * Parses an expression
     * @return appropriate term
     * @throws SyntaxErrorException
     */
    //Expression = Term { ("+"|"-") Term }
    private Optional<ExpressionNode> parseExpression() throws SyntaxErrorException {
        Optional<ExpressionNode> left = parseTerm();
        while(tokenManager.peek(0).get().getType() == Token.TokenTypes.PLUS || tokenManager.peek(0).get().getType() == Token.TokenTypes.MINUS){
            MathOpNode mathOpNode = new MathOpNode();
            mathOpNode.left = left.get();
            if(tokenManager.matchAndRemove(Token.TokenTypes.PLUS).isPresent()) {
                mathOpNode.op = MathOpNode.MathOperations.add;
            }
            else if(tokenManager.matchAndRemove(Token.TokenTypes.MINUS).isPresent()) {
                mathOpNode.op = MathOpNode.MathOperations.subtract;
            }
            mathOpNode.right = parseTerm().get();
            left = Optional.of(mathOpNode);
        }
        return left;
    }

    /**
     * Parses a term
     * @return Expression term
     * @throws SyntaxErrorException
     */
    //Factor { ("*"|"/"|"%") Factor }
    private Optional<ExpressionNode> parseTerm() throws SyntaxErrorException {
        Optional<ExpressionNode> left = parseFactor();
        while((tokenManager.peek(0).get().getType() == Token.TokenTypes.TIMES || tokenManager.peek(0).get().getType() == Token.TokenTypes.DIVIDE || tokenManager.peek(0).get().getType() == Token.TokenTypes.MODULO)) {
            MathOpNode mathOpNode = new MathOpNode();
            mathOpNode.left = left.get();
            if(tokenManager.matchAndRemove(Token.TokenTypes.TIMES).isPresent()) {
                mathOpNode.op = MathOpNode.MathOperations.multiply;
            }
            else if(tokenManager.matchAndRemove(Token.TokenTypes.DIVIDE).isPresent()) {
                mathOpNode.op = MathOpNode.MathOperations.divide;
            }
            else if(tokenManager.matchAndRemove(Token.TokenTypes.MODULO).isPresent()) {
                mathOpNode.op = MathOpNode.MathOperations.modulo;
            }
            mathOpNode.right = parseFactor().get();
            left = Optional.of(mathOpNode);
        }
            return left;
    }

    /**
     * Parses a factor
     * @return Corresponding Expression node
     * @throws SyntaxErrorException
     */
    //= NumberLiteral | VariableReference | "true" | "false" | StringLiteral | CharacterLiteral
    // | MethodCallExpression | "(" Expression ")" | "new" Identifier "(" [Expression {"," Expression } ")"
    private Optional<ExpressionNode> parseFactor() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.TRUE).isPresent()){
            BooleanLiteralNode booleanLiteralNode = new BooleanLiteralNode(true);
            return Optional.of(booleanLiteralNode);
        }
        else if(tokenManager.matchAndRemove(Token.TokenTypes.FALSE).isPresent()){
            BooleanLiteralNode booleanLiteralNode = new BooleanLiteralNode(false);
            return Optional.of(booleanLiteralNode);
        }
        else if(tokenManager.peek(0).get().getType() == Token.TokenTypes.WORD && (tokenManager.peek(1).get().getType() == Token.TokenTypes.DOT || tokenManager.peek(1).get().getType() == Token.TokenTypes.LPAREN)){
            return Optional.of(methodCallExpression().get());
        }
        else if(tokenManager.peek(0).get().getType() == Token.TokenTypes.WORD){
            return Optional.of(parseVariableReference().get());
        }
        else if(tokenManager.peek(0).get().getType() == Token.TokenTypes.QUOTEDSTRING){
            StringLiteralNode stringLiteralNode = new StringLiteralNode();
            stringLiteralNode.value = tokenManager.matchAndRemove(Token.TokenTypes.QUOTEDSTRING).get().getValue();
            return Optional.of(stringLiteralNode);
        }
        else if(tokenManager.peek(0).get().getType() == Token.TokenTypes.QUOTEDCHARACTER){
            CharLiteralNode charLiteralNode = new CharLiteralNode();
            charLiteralNode.value = tokenManager.matchAndRemove(Token.TokenTypes.QUOTEDCHARACTER).get().getValue().charAt(0);
            return Optional.of(charLiteralNode);
        }
        else if(tokenManager.peek(0).get().getType() == Token.TokenTypes.NUMBER){
            NumericLiteralNode numericLiteralNode = new NumericLiteralNode();
            numericLiteralNode.value = Float.parseFloat(tokenManager.matchAndRemove(Token.TokenTypes.NUMBER).get().getValue());
            return Optional.of(numericLiteralNode);
        }
        else if(tokenManager.matchAndRemove(Token.TokenTypes.LPAREN).isPresent()){
            ExpressionNode left = parseExpression().get();
            if(tokenManager.matchAndRemove(Token.TokenTypes.RPAREN).isEmpty()){
                throw new SyntaxErrorException("missing close parenthesis", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }
            return Optional.of(left);
        }
        else if(tokenManager.matchAndRemove(Token.TokenTypes.NEW).isPresent()){
            NewNode newNode = new NewNode();
            if(tokenManager.peek(0).get().getType() != Token.TokenTypes.WORD){
                throw new SyntaxErrorException("new instance must have name", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }
            newNode.className = tokenManager.matchAndRemove(Token.TokenTypes.WORD).get().getValue();
            if(tokenManager.matchAndRemove(Token.TokenTypes.LPAREN).isEmpty()){
                throw new SyntaxErrorException(" must have name (", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }
            Optional<ExpressionNode> parameter = parseExpression();
            if(parameter.isPresent()){
                 newNode.parameters.add(parameter.get());
                 while (tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()){
                     newNode.parameters.add(parseExpression().get());
                 }
        }
            if(tokenManager.matchAndRemove(Token.TokenTypes.RPAREN).isEmpty()){
                throw new SyntaxErrorException(" must have name )", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
            }
            return Optional.of(newNode);
        }
        return Optional.empty();
    }
    /**
     * Parses a boolean expression term
     * @return BooleanOp node
     * @throws SyntaxErrorException
     */
    //BoolExpFactor {("and"|"or") BoolExpTerm} | "not" BoolExpTerm
    private Optional<ExpressionNode> BoolExpTerm() throws SyntaxErrorException {
        ExpressionNode leftSide;
        if(tokenManager.matchAndRemove(Token.TokenTypes.NOT).isPresent()){
            NotOpNode notOpNode = new NotOpNode();
            notOpNode.left = BoolExpFactor().get();
            return Optional.of(notOpNode);
        }
        leftSide = BoolExpFactor().get();
            while(tokenManager.peek(0).get().getType() == Token.TokenTypes.AND || tokenManager.peek(0).get().getType() == Token.TokenTypes.OR) {
                BooleanOpNode booleanOpNode = new BooleanOpNode();
                booleanOpNode.left = leftSide;

                if (tokenManager.matchAndRemove(Token.TokenTypes.AND).isPresent()) {
                    booleanOpNode.op = BooleanOpNode.BooleanOperations.and;
                } else if (tokenManager.matchAndRemove(Token.TokenTypes.OR).isPresent()) {
                    booleanOpNode.op = BooleanOpNode.BooleanOperations.or;
                }
                booleanOpNode.right = BoolExpFactor().get();
                leftSide = booleanOpNode;
            }

        return Optional.of(leftSide);
    }

    /**
     * Parses a boolean expression factor
     * @return Compare Node
     * @throws SyntaxErrorException
     */
    //MethodCallExpression | (Expression ( "==" | "!=" | "<=" | ">=" | ">" | "<" ) Expression) | VariableReference
    private Optional<ExpressionNode> BoolExpFactor() throws SyntaxErrorException {
        //stub out methodCallExpression for now
        CompareNode compareNode = new CompareNode();
        ExpressionNode leftOp = parseExpression().get();
        compareNode.left = leftOp;
        if(tokenManager.matchAndRemove(Token.TokenTypes.EQUAL).isPresent()){
            compareNode.op = CompareNode.CompareOperations.eq ;
        }
        else if(tokenManager.matchAndRemove(Token.TokenTypes.NOTEQUAL).isPresent()){
            compareNode.op = CompareNode.CompareOperations.ne ;
        }
        else if(tokenManager.matchAndRemove(Token.TokenTypes.LESSTHANEQUAL).isPresent()){
            compareNode.op = CompareNode.CompareOperations.le ;
        }
        else if(tokenManager.matchAndRemove(Token.TokenTypes.GREATERTHANEQUAL).isPresent()){
            compareNode.op = CompareNode.CompareOperations.ge ;
        }
        else if(tokenManager.matchAndRemove(Token.TokenTypes.GREATERTHAN).isPresent()){
            compareNode.op = CompareNode.CompareOperations.gt ;
        }
        else if(tokenManager.matchAndRemove(Token.TokenTypes.LESSTHAN).isPresent()){
            compareNode.op = CompareNode.CompareOperations.lt ;
        }
        else{//if just var reference
            return Optional.of(leftOp);
        }
        ExpressionNode rightOp = parseExpression().get();
        compareNode.right = rightOp;
        return Optional.of(compareNode);
    }

    /**
     * Parses a method call
     * @return MethodCallStatementNode
     * @throws SyntaxErrorException
     */
    private Optional<MethodCallStatementNode> methodCall() throws SyntaxErrorException {
        MethodCallStatementNode methodCallNode = new MethodCallStatementNode();
        methodCallNode.returnValues.add(parseVariableReference().get());
        while(tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()){
            methodCallNode.returnValues.add(parseVariableReference().get());
        }
        tokenManager.matchAndRemove(Token.TokenTypes.ASSIGN);
        MethodCallExpressionNode methodCallExpressionNode = methodCallExpression().get();
        methodCallNode.objectName = methodCallExpressionNode.objectName;
        methodCallNode.methodName = methodCallExpressionNode.methodName;
        methodCallNode.parameters = methodCallExpressionNode.parameters;
        return Optional.of(methodCallNode);
    }

    /**
     * Parses a method call expression
     * @return MethodCallExpressionNode
     * @throws SyntaxErrorException
     */
    //= [Identifier "."] Identifier "(" [Expression {"," Expression }] ")"
    private Optional<MethodCallExpressionNode> methodCallExpression() throws SyntaxErrorException {
        MethodCallExpressionNode methodCallExpressionNode = new MethodCallExpressionNode();
        if(tokenManager.peek(0).get().getType() == Token.TokenTypes.WORD && tokenManager.peek(1).get().getType() == Token.TokenTypes.DOT){
            methodCallExpressionNode.objectName = Optional.ofNullable(tokenManager.matchAndRemove(Token.TokenTypes.WORD).get().getValue());//object name
            tokenManager.matchAndRemove(Token.TokenTypes.DOT);
            methodCallExpressionNode.methodName = tokenManager.matchAndRemove(Token.TokenTypes.WORD).get().getValue();//the method name also
        }
        //check if not simple method call
        else if(tokenManager.peek(0).get().getType() != Token.TokenTypes.WORD || tokenManager.peek(1).get().getType() != Token.TokenTypes.LPAREN){
            return Optional.empty();
        }
        else{//if there isnt a dot then the original word must be method name
             methodCallExpressionNode.objectName = Optional.empty();
             methodCallExpressionNode.methodName = tokenManager.matchAndRemove(Token.TokenTypes.WORD).get().getValue();
        }
        //parse parameters
        if(tokenManager.matchAndRemove(Token.TokenTypes.LPAREN).isEmpty()){
            return Optional.empty();
        }
        Optional<ExpressionNode> parameter = parseExpression();
        if(parameter.isPresent()){
            methodCallExpressionNode.parameters.add(parameter.get());
            while(tokenManager.matchAndRemove(Token.TokenTypes.COMMA).isPresent()){
                methodCallExpressionNode.parameters.add(parseExpression().get());
            }
        }
        tokenManager.matchAndRemove(Token.TokenTypes.RPAREN);
        return Optional.of(methodCallExpressionNode);
    }

    /**
     * parses method in a class
     * @return method decleration node
     * @throws SyntaxErrorException
     */
    private Optional<MethodDeclarationNode> parseMethodDecleration() throws SyntaxErrorException {
        MethodDeclarationNode methodNode = new MethodDeclarationNode();
        methodNode.isShared = tokenManager.matchAndRemove(Token.TokenTypes.SHARED).isPresent();
        methodNode.isPrivate = tokenManager.matchAndRemove(Token.TokenTypes.PRIVATE).isPresent();
        Optional<Token> methodName = tokenManager.matchAndRemove(Token.TokenTypes.WORD);//store name for class decl.
        if(methodName.isEmpty()) {
            throw new SyntaxErrorException("class method must have name",tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        methodNode.name = methodName.get().getValue();
        if(tokenManager.matchAndRemove(Token.TokenTypes.LPAREN).isEmpty()) {
            throw new SyntaxErrorException("must have (", tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        //check parameters
        while (tokenManager.matchAndRemove(Token.TokenTypes.RPAREN).isEmpty()) {
            methodNode.parameters.add(parseVariableDecleration());
            parseParameters();
        }//check for return values
        requireColon();
        while (tokenManager.matchAndRemove(Token.TokenTypes.NEWLINE).isEmpty() && tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty() && !tokenManager.done()) {
            methodNode.returns.add(parseVariableDecleration());
            requireComma();
        }//if multiple newlines after method
        if(!tokenManager.done() && tokenManager.peek(0).get().getType() == Token.TokenTypes.NEWLINE){
            requireNewline();
        }
        //check for local variables
        if(!tokenManager.done() && tokenManager.peek(0).get().getType() != Token.TokenTypes.INDENT) {
            return Optional.of(methodNode); // if no ident after method decleration, then there are cant be vars or statements
        }
        parseIndents();
        while(tokenManager.nextTwoTokensMatch(Token.TokenTypes.WORD, Token.TokenTypes.WORD)){
            methodNode.locals.add(parseVariableDecleration());
            if(!tokenManager.done() && tokenManager.peek(0).get().getType() != Token.TokenTypes.DEDENT) {
                requireNewline();
                parseIndents();
            }
        }
        //check for statements
        if(!tokenManager.done() && tokenManager.peek(0).get().getType() != Token.TokenTypes.DEDENT) {
            methodNode.statements.addAll(statements());
        }
        return Optional.of(methodNode);
    }

    /**
     * parses a statement, checks which of 4 options
     * @return a statement node
     * @throws SyntaxErrorException
     */
    private Optional<StatementNode> parseStatement() throws SyntaxErrorException {
        if(tokenManager.peek(0).get().getType() == Token.TokenTypes.IF) {
            return parseIfNode();
        } else if (tokenManager.peek(0).get().getType() == Token.TokenTypes.LOOP) {
             return parseLoop();
        }else {
            return disambiguate();
        }
    }

    /**
     * parses statements, while none left
     * @return a statement node
     * @throws SyntaxErrorException
     */
    private List<StatementNode> statements() throws SyntaxErrorException {
        List<StatementNode> statementNodes = new ArrayList<>();
        Optional<StatementNode> st = parseStatement();
        while(st.isPresent()){
            statementNodes.add(st.get());
            if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isPresent()){
                break;
            }
            if(tokenManager.peek(0).get().getType() == Token.TokenTypes.NEWLINE) {//incase there are different types of statements
                requireNewline();
            }
            st = parseStatement();
        }
        return statementNodes;
    }

    /**
     * Disambiguate between an assignment and method call expression
     * @return Statement Node
     * @throws SyntaxErrorException
     */
    private Optional<StatementNode> disambiguate() throws SyntaxErrorException {
        Optional<MethodCallExpressionNode> methodCallExpressionNode = methodCallExpression();
        if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isPresent()){
            return Optional.empty();
        }
        if(methodCallExpressionNode.isPresent()){
            MethodCallStatementNode methodCallStatementNode = new MethodCallStatementNode(methodCallExpressionNode.get());
            return Optional.of(methodCallStatementNode);
        }
        if(tokenManager.peek(0).get().getType() != Token.TokenTypes.WORD) {
            return Optional.empty();
        }
        if(tokenManager.peek(1).get().getType() == Token.TokenTypes.COMMA) {
            return Optional.of(methodCall().get());
        }
        else{
            return parseAssignment();
        }
    }

    /**
     * parses a class
     * @return a class node
     * @throws SyntaxErrorException
     */
    private Optional<ClassNode> parseClasses() throws SyntaxErrorException {
        if(tokenManager.matchAndRemove(Token.TokenTypes.CLASS).isEmpty()) {
            return Optional.empty();
        }
        ClassNode classNode = new ClassNode();
        Optional<Token> className = tokenManager.matchAndRemove(Token.TokenTypes.WORD);//store name for class decl.
        if(className.isEmpty()) {
            throw new SyntaxErrorException("class must have name",tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        classNode.name = className.get().getValue();
        //check if class implents any interfaces
        if(tokenManager.matchAndRemove(Token.TokenTypes.IMPLEMENTS).isPresent()) {
            while(tokenManager.peek(0).get().getType() != (Token.TokenTypes.NEWLINE)) {
                classNode.interfaces.add(tokenManager.matchAndRemove(Token.TokenTypes.WORD).get().getValue());
                requireComma();
            }
        }
        requireNewline();
        if(tokenManager.matchAndRemove(Token.TokenTypes.INDENT).isEmpty()) {
            throw new SyntaxErrorException("indent must follow interface declaration",tokenManager.getCurrentLine(), tokenManager.getCurrentColumnNumber());
        }
        parseIndents();//if multiple indents
        while(!tokenManager.done()) {//checks if a member
            if(tokenManager.nextTwoTokensMatch(Token.TokenTypes.WORD , Token.TokenTypes.WORD )) {
                classNode.members.add(parseMember().get());
                if(!tokenManager.done() && tokenManager.peek(0).get().getType() != Token.TokenTypes.DEDENT) {
                    if(tokenManager.peek(0).get().getType() == Token.TokenTypes.NEWLINE){
                        requireNewline();
                    }
                    parseIndents();
                }
            }
            if(tokenManager.peek(0).get().getType() == Token.TokenTypes.CONSTRUCT) {//checks if a constructor
                classNode.constructors.add(parseConstructor().get());
            }
            if(tokenManager.peek(0).get().getType() == Token.TokenTypes.NEWLINE){
                requireNewline();
            }
            if(tokenManager.nextTwoTokensMatch(Token.TokenTypes.WORD, Token.TokenTypes.LPAREN) || tokenManager.peek(0).get().getType() == Token.TokenTypes.SHARED || tokenManager.peek(0).get().getType() == Token.TokenTypes.PRIVATE ){//checks if a method
                classNode.methods.add(parseMethodDecleration().get());
            }
            while(!tokenManager.done()){
                if(tokenManager.matchAndRemove(Token.TokenTypes.DEDENT).isEmpty()) {
                    break;
                }
            }
            if (tokenManager.done()) {
                break;  // End parsing methods at end
            }
        }
        return Optional.of(classNode);
    }

    // Tran = { Class | Interface }
    public void Tran() throws SyntaxErrorException {
        while(!tokenManager.done()) {
            if(tokenManager.peek(0).get().getType() == Token.TokenTypes.INTERFACE) {
                root.Interfaces.addAll(parseInterface().get());
            }
            else if(tokenManager.peek(0).get().getType() == Token.TokenTypes.CLASS) {
                root.Classes.add(parseClasses().get());
            }
        }
    }
}
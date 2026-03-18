package compiler.Interpreter;

import compiler.AST.BuiltInMethodDeclarationNode;

import java.util.LinkedList;
import java.util.List;


public class ConsoleTimes extends BuiltInMethodDeclarationNode {
    public LinkedList<Float> console = new LinkedList<>();
    @Override
    public List<InterpreterDataType> Execute(List<InterpreterDataType> params) {


        return List.of();
    }
}

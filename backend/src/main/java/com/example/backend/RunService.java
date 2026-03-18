package com.example.backend;

import compiler.AST.TranNode;
import compiler.Interpreter.ConsoleWrite;
import compiler.Interpreter.Interpreter;
import compiler.Lexer;
import compiler.Parser;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RunService {

    public String run(String input) {
        var tranNode = execute(input);
        var c = getConsole(tranNode);
        System.out.println(c.size());
        return c.get(0);
    }

    private static List<String> getConsole(TranNode tn) {
        for (var c : tn.Classes) {
            if (c.name.equals("console")) {
                for (var m : c.methods) {
                    if (m.name.equals("write")) {
                        return ((ConsoleWrite) m).console;
                    }
                }
            }
        }
        throw new RuntimeException("Unable to find console");
    }



    private static TranNode execute(String program) {
        var l  = new Lexer(program);
        try {
            var tokens = l.Lex();
            var tran = new TranNode();
            var p = new Parser(tran,tokens);
            p.Tran();
            //System.out.println(tran.toString());
            var i = new Interpreter(tran);
            i.start();
            return tran;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}

//package compiler;
//
//import compiler.AST.TranNode;
//import compiler.Interpreter.Interpreter;
//import compiler.Interpreter.ConsoleWrite;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//
//import java.util.List;
//
//public class InterpreterTests {
//    @Test
//    public void SimpleAdd() {
//        String program = """
//                class SimpleAdd
//
//                    shared start()
//                        number x
//                        number y
//                        number z
//
//                        x = 6
//                        y = 6
//                        z = x + y
//                        console.write(z)
//                """;
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(1,c.size());
//        Assertions.assertEquals("12.0",c.getFirst());
//    }
//
//    @Test
//    public void SimpleAddInstantiate() {
//        String program = """
//                class SimpleAdd
//                    number x
//                    number y
//
//                    construct()
//                        x = 6
//                        y = 6
//
//                    add()
//                        number z
//                        z = x + y
//                        console.write(z)
//
//                    shared start()
//                        SimpleAdd t
//                        t = new SimpleAdd()
//                        t.add()
//
//                """;
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(1,c.size());
//        Assertions.assertEquals("12.0",c.getFirst());
//    }
//
//    @Test
//    public void SimpleAddInstantiateAndPrint() {
//        String program = """
//                class SimpleAdd
//                    number x
//                    number y
//
//                    construct()
//                        x = 6
//                        y = 6
//
//                    add()
//                        number z
//                        z = x + y
//                        console.write(z)
//
//                    shared start()
//                        SimpleAdd t
//                        t = new SimpleAdd()
//                        t.add()
//
//                """;
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(1,c.size());
//        Assertions.assertEquals("12.0",c.getFirst());
//    }
//
//    @Test
//    public void Loop1() {
//        String program = "class LoopOne\n" +
//                         "    shared start()\n" +
//                         "        boolean keepGoing\n" +
//                         "        number n\n" +
//                         "        n = 0\n" +
//                         "        keepGoing = true\n" +
//                         "        loop keepGoing\n" +
//                         "            if n >= 15\n" +
//                         "                keepGoing = false\n" +
//                         "            else\n" +
//                         "                n = n + 1\n" +
//                         "                console.write(n)\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(15,c.size());
//        Assertions.assertEquals("1.0",c.getFirst());
//        Assertions.assertEquals("15.0",c.getLast());
//    }
//
//    @Test
//    public void student() {
//        String program = "class student\n" +
//                "    number gradea\n" +
//                "    number gradeb\n" +
//                "    number gradec\n" +
//                "    string firstname\n" +
//                "    string lastname\n" +
//                "    \n" +
//                "    construct (string fname, string lname, number ga, number gb, number gc)\n" +
//                "        firstname = fname\n" +
//                "        lastname = lname\n" +
//                "        gradea = ga\n" +
//                "        gradeb = gb\n" +
//                "        gradec = gc\n" +
//                "    \n" +
//                "    getAverage() : number avg \n" +
//                "        avg = (gradea + gradeb + gradec)/3\n" +
//                "    \n" +
//                "    print() \n" +
//                "        console.write(firstname, \" \", lastname, \" \", getAverage())\n" +
//                "    \n" +
//                "    shared start()\n" +
//                "        student sa\n" +
//                "        student sb\n" +
//                "        student sc\n" +
//                "        sa = new student(\"michael\",\"phipps\",100,99,98)\n" +
//                "        sb = new student(\"tom\",\"johnson\",80,75,83)\n" +
//                "        sc = new student(\"bart\",\"simpson\",32,25,33)\n" +
//                "        sa.print()\n" +
//                "        sb.print()\n" +
//                "        sc.print()\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(3,c.size());
//        Assertions.assertEquals("michael phipps 99.0",c.getFirst());
//        Assertions.assertEquals("bart simpson 30.0",c.getLast());
//    }
//
//    @Test
//    public void IF() {
//        String program = "class IfOne\n" +
//                "    shared start()\n" +
//                "        boolean keepGoing\n" +
//                "        number n\n" +
//                "        n = 0\n" +
//                "        keepGoing = true\n" +
//                "        if n >= 15\n" +
//                "            keepGoing = false\n" +
//                "        else\n" +
//                "            n = n + 1\n" +
//                "            console.write(n)\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(1,c.size());
//        Assertions.assertEquals("1.0",c.getFirst());
//        //Assertions.assertEquals("1.0",c.getLast());
//    }
//
//    @Test
//    public void IF2() {
//        String program = "class IfOne\n" +
//                "    shared start()\n" +
//                "        boolean keepGoing\n" +
//                "        number n\n" +
//                "        number z\n" +
//                "        keepGoing = true\n" +
//                "        n = 10\n" +
//                "        z = 5\n" +
//                "        if keepGoing\n" +
//                "            console.write(n)\n" +
//                "            n=4\n" +
//                "        else\n" +
//                "            console.write(\"sad\")\n"+
//                "        if z > n\n" +
//                "            if keepGoing == false\n" +
//                "                console.write(\"sad\")\n"+
//                "            else\n" +
//                "                console.write(n)\n" +
//                "                console.write(\"It Changed!\")\n";
//
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(3,c.size());
//        Assertions.assertEquals("10.0",c.getFirst());
//        Assertions.assertEquals("It Changed!",c.getLast());
//        Assertions.assertEquals("4.0",c.get(1));
//    }
//
//    @Test
//    public void BooleanOP() {
//        String program = "class IfOne\n" +
//                "    shared start()\n" +
//                "        boolean keepGoing\n" +
//                "        number n\n" +
//                "        n = 5\n" +
//                "        keepGoing = true\n" +
//                "        if n < 15 && n < 5 || keepGoing\n" +
//                "            console.write(\"Yay\")\n"+
//                "        else\n" +
//                "            console.write(\"nay\")\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(1,c.size());
//        Assertions.assertEquals("Yay",c.getFirst());
//        //Assertions.assertEquals("1.0",c.getLast());
//    }
//
//    @Test
//    public void NotOp() {
//        String program = "class LoopOne\n" +
//                "    shared start()\n" +
//                "        boolean keepGoing\n" +
//                "        number n\n" +
//                "        n = 0\n" +
//                "        keepGoing = false\n" +
//                "        loop !keepGoing\n" +
//                "            if n < 15\n" +
//                "                n = n + 1\n" +
//                "                console.write(n)\n\n" +
//                "            else\n" +
//                "                keepGoing = true\n\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(15,c.size());
//        Assertions.assertEquals("1.0",c.getFirst());
//        Assertions.assertEquals("15.0",c.getLast());
//    }
//
//    @Test
//    public void MathExpression() {
//        String program = "class Tran\n" +
//                "    shared start()\n" +
//                "        number a\n"+
//                "        a= 1+(8-5)*7\n"+
//                "        console.write(a)\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(1,c.size());
//        Assertions.assertEquals("22.0",c.getFirst());
//        //Assertions.assertEquals("1.0",c.getLast());
//    }
//    @Test
//    public void Loop2() {
//        String program = "class LoopOne\n" +
//                "    shared start()\n" +
//                "        boolean keepGoing\n" +
//                "        number n\n" +
//                "        n = 0\n" +
//                "        keepGoing = true\n" +
//                "        loop n < 15\n" +
//                "            if n >= 15\n" +
//                "                keepGoing = false\n" +
//                "            else\n" +
//                "                n = n + 1\n" +
//                "                console.write(n)\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(15,c.size());
//        Assertions.assertEquals("1.0",c.getFirst());
//        Assertions.assertEquals("15.0",c.getLast());
//    }
//
//    @Test
//    public void Loop3() {
//        String program = "class LoopOne\n" +
//                "    shared start()\n" +
//                "        number n\n" +
//                "        n = 10\n" +
//                "        loop n.times()\n" +
//                "            console.write(n)\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(10,c.size());
////        Assertions.assertEquals("1.0",c.getFirst());
////        Assertions.assertEquals("15.0",c.getLast());
//    }
//    @Test
//    public void Loop4() {
//        String program = "class LoopOne\n" +
//                "    shared start()\n" +
//                "        number n\n" +
//                "        number temp\n" +
//                "        n = 10\n" +
//                "        loop temp = n.times() {this loop is being assigned to variable n}\n" +
//                "            console.write(temp)\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(10,c.size());
//        Assertions.assertEquals("1.0",c.getFirst());
//        Assertions.assertEquals("10.0",c.getLast());
//    }
//
//    @Test
//    public void student1() {
//        String program = "class student\n" +
//                "    number gradea\n" +
//                "    number gradeb\n" +
//                "    number gradec\n" +
//                "    string firstname\n" +
//                "    string lastname\n" +
//                "    \n" +
//                "    construct (string fname, string lname, number ga, number gb, number gc)\n" +
//                "        firstname = fname\n" +
//                "        lastname = lname\n" +
//                "        gradea = ga\n" +
//                "        gradeb = gb\n" +
//                "        gradec = gc\n" +
//                "    \n" +
//                "    getAverage() : number avg \n" +
//                "        avg = (gradea + gradeb + gradec)/3\n" +
//                "    \n" +
//                "    print() \n" +
//                "        console.write(firstname, \" \", lastname, \" \", gradeb)\n" +
//                "    \n" +
//                "    shared start()\n" +
//                "        student sa\n" +
//                "        student sb\n" +
//                "        student sc\n" +
//                "        sa = new student(\"michael\",\"phipps\",100,99,98)\n" +
//                "        sb = new student(\"tom\",\"johnson\",80,75,83)\n" +
//                "        sc = new student(\"bart\",\"simpson\",32,25,33)\n" +
//                "        sa.print()\n" +
//                "        sb.print()\n" +
//                "        sc.print()\n";
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(3,c.size());
//        Assertions.assertEquals("michael phipps 99.0",c.getFirst());
//        Assertions.assertEquals("bart simpson 25.0",c.getLast());
//    }
//
//    @Test
//    public void multipleReturns() {
//        String program = """
//                class SimpleAdd
//
//
//                    shared getNums() : number a, number b, number c
//                        a=1
//                        b=10
//                        c=100
//
//                    shared start()
//                        number w
//                        number l
//                        number r
//                        w, l, r = getNums()
//                        console.write(w, \" \", l, \" \", r)
//
//                """;
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(1,c.size());
//        Assertions.assertEquals("1.0 10.0 100.0",c.getFirst());
//    }
//
//
//    @Test
//    public void SharedMethods() {
//        String program = """
//                class SimpleAdd
//
//                    shared print()
//                        number z
//                        z = 10
//                        console.write(z)
//
//                    shared start()
//                        print()
//
//                """;
//        var tranNode = run(program);
//        var c = getConsole(tranNode);
//        Assertions.assertEquals(1,c.size());
//        Assertions.assertEquals("10.0",c.getFirst());
//    }
//
////    @Test
////    public void MethodsOfMembers() {
////        String program = """
////                class SimpleAdd
////
////                    shared print()
////                        number z
////                        z = 10
////                        console.write(z)
////
////                class myclass
////
////                    SimpleAdd myobj
////                    myobj = new SimpleAdd()
////
////                    shared start()
////                        myobj.print()
////
////                """;
////        var tranNode = run(program);
////        var c = getConsole(tranNode);
////        Assertions.assertEquals(1,c.size());
////        Assertions.assertEquals("10.0",c.getFirst());
////    }
//
//
//    private static List<String> getConsole(TranNode tn) {
//        for (var c : tn.Classes)
//            if (c.name.equals("console")) {
//                for (var m : c.methods)  {
//                    if (m.name.equals("write")) {
//                        return ((ConsoleWrite)m).console;
//                    }
//                }
//            }
//        throw new RuntimeException("Unable to find console");
//    }
//
//
//
//    private static TranNode run(String program) {
//        var l  = new Lexer(program);
//        try {
//            var tokens = l.Lex();
//            var tran = new TranNode();
//            var p = new Parser(tran,tokens);
//            p.Tran();
//            System.out.println(tran.toString());
//            var i = new Interpreter(tran);
//            i.start();
//            return tran;
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//}

/* 
 *  Java Embedded Language Analyzer(JELAN)
 *
 *  Copyright (C) 2008 Steve Potter (steve@riverbed.demon.co.uk)
 *
 *  This file is part of the Java Embedded Language Analyzer(JELAN).
 *
 *  JELAN is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU Lesser General Public License as
 *  published by the Free Software Foundation, either version 3 of
 *  the License, or (at your option) any later version.
 *
 *  JELAN is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public
 *  License along with JELAN.  If not, see <http://www.gnu.org/licenses/>.
 */
package riverbed.jelan.test;

import static riverbed.jelan.lexer.softlexer.LexMethods.aChar;
import static riverbed.jelan.lexer.softlexer.LexMethods.choice;
import static riverbed.jelan.lexer.softlexer.LexMethods.make;
import static riverbed.jelan.lexer.softlexer.LexMethods.mapChoice;
import static riverbed.jelan.lexer.softlexer.LexMethods.opt;
import static riverbed.jelan.lexer.softlexer.LexMethods.repeat;
import static riverbed.jelan.lexer.softlexer.LexMethods.seq;
import static riverbed.jelan.lexer.softlexer.LexMethods.token;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.DebugCharSource;
import riverbed.jelan.lexer.DebugLexer;
import riverbed.jelan.lexer.LexException;
import riverbed.jelan.lexer.Lexer;
import riverbed.jelan.lexer.StringCharSource;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.lexer.charset.CharSet;
import riverbed.jelan.lexer.charset.CharSetFactory;
import riverbed.jelan.lexer.softlexer.Lex;
import riverbed.jelan.lexer.softlexer.LexGrammar;
import riverbed.jelan.lexer.softlexer.SoftLexer;
import riverbed.jelan.parser.GrammarException;
import riverbed.jelan.parser.ParseException;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.DebugParser;
import riverbed.jelan.parser.softparser.ParseGrammar;
import riverbed.jelan.parser.softparser.ParseHandler;
import riverbed.jelan.parser.softparser.RuleMethods;
import riverbed.jelan.parser.softparser.SeqRule;
import riverbed.jelan.parser.softparser.SoftParser;
import riverbed.jelan.parser.standardtokens.KeywordFactory;
import riverbed.jelan.parser.standardtokens.KeywordToken;
import riverbed.jelan.parser.standardtokens.NumberToken;
import riverbed.jelan.parser.standardtokens.SpecialToken;

public class ExpressionEvaluator {

    /** Destination for all log output */
    private static final Log log = LogFactory.getLog(ExpressionEvaluator.class);
    
    public static ParseGrammar getGrammar() {
        return grammar;
    }
    
    public static LexGrammar getLexGrammar() {
        return lexGrammar;
    }

    private abstract static class Operation {
        public abstract void execute(Stack<BigDecimal> stack);
    }
        
    private static final Operation ADD_OP  = new Operation() {
        public void execute(Stack<BigDecimal> stack) {
            BigDecimal top = stack.pop();
            stack.push(stack.pop().add(top));
        }
        public String toString(){return "add"; }
    };
        
    private static final Operation SUB_OP  = new Operation() {
        public void execute(Stack<BigDecimal> stack) {
            BigDecimal top = stack.pop();
            stack.push(stack.pop().subtract(top));
        }
        public String toString(){return "sub"; }
    };

    private static final Operation DIV_OP  = new Operation() {
        public void execute(Stack<BigDecimal> stack) {
            BigDecimal top = stack.pop();
            stack.push(stack.pop().divide(top));
        }
        public String toString(){return "div"; }
    };

    private static final Operation MULT_OP  = new Operation() {
        public void execute(Stack<BigDecimal> stack) {
            BigDecimal top = stack.pop();
            stack.push(stack.pop().multiply(top));
        }
        public String toString(){return "mult"; }
    };
    
    private static final Operation EXP_OP  = new Operation() {
        public void execute(Stack<BigDecimal> stack) {
            BigDecimal top = stack.pop();
            stack.push(stack.pop().pow(top.intValueExact()));
        }
        public String toString(){return "exp"; }
    };
    
    private static final Operation MOD_OP  = new Operation() {
        public void execute(Stack<BigDecimal> stack) {
            BigDecimal top = stack.pop();
            stack.push(stack.pop().remainder(top));
        }
        public String toString(){return "mod"; }
    };
    
    private static final Operation MIN_OP  = new Operation() {
        public void execute(Stack<BigDecimal> stack) {
            BigDecimal top = stack.pop();
            stack.push(stack.pop().min(top));
        }
        public String toString(){return "min"; }
    };
    
    private static final Operation MAX_OP  = new Operation() {
        public void execute(Stack<BigDecimal> stack) {
            BigDecimal top = stack.pop();
            stack.push(stack.pop().max(top));
        }
    };

    private static class ValueOp extends Operation {
        private BigDecimal value;

        public ValueOp(BigDecimal value) {
            this.value = value;
        }
        
        public void execute(Stack<BigDecimal> stack) {
            stack.push(value);
        }
        
        public String toString(){return "value " + value; }
    }
    
    private static class Evaluator implements ParseHandler {
        private List<Operation> opList = new ArrayList<Operation>();
        private Stack<Operation> opStack = new Stack<Operation>();

        public BigDecimal execute() {
            Stack<BigDecimal> valueStack = new Stack<BigDecimal>();
            for (int i=0; i < opList.size(); i++) {
                Operation op = opList.get(i); 
                if (log.isDebugEnabled()) log.debug(op);
                op.execute(valueStack);
            }
            return valueStack.pop();
        }

        public void startCall(Object marker) { }

        public void endCall(Object marker, boolean matched) {
            if (matched) {
                Operation op = opStack.pop();
                opList.add(op);
            }
        }

        public void saveToken(Object key, Token token) {
            if (key == NUMBER)
                opList.add(new ValueOp(((NumberToken)token).bigDecimal()));
            else if (key == NEG_NUMBER) 
                // Bit of a cheat re-using the BigDecimal parser
                opList.add(new ValueOp(((NumberToken)token).bigDecimal().negate()));
            else if (key == OPERATOR)
                opStack.push(opMap.get(token));
            else
                throw new RuntimeException("NUMBER or OPERATOR expected: " + key);
        }
                
    }
    
    public static final SpecialToken
        EQ              = new SpecialToken("="),
        DOT             = new SpecialToken("."),
        OPEN            = new SpecialToken("("),
        CLOSE           = new SpecialToken(")"),
        PLUS            = new SpecialToken("+"),
        MINUS           = new SpecialToken("-"),
        STAR            = new SpecialToken("*"),
        DIV             = new SpecialToken("/"),
        COMMA           = new SpecialToken(","),
        MOD             = new SpecialToken("%"),
        EXP             = new SpecialToken("^");

    public static final KeywordToken
        MAX             = new KeywordToken("max"),
        MIN             = new KeywordToken("min");

    private static Map<Token, Operation> opMap = new HashMap<Token, Operation>();
    
    static {
        opMap.put(STAR, MULT_OP);
        opMap.put(PLUS, ADD_OP);
        opMap.put(MINUS, SUB_OP);
        opMap.put(DIV, DIV_OP);
        opMap.put(EXP, EXP_OP);
        opMap.put(MOD, MOD_OP);
        opMap.put(MIN, MIN_OP);
        opMap.put(MAX, MAX_OP);
    }
    
    private static final Object NUMBER = new Object();
    private static final Object NEG_NUMBER = new Object();
    private static final Object OPERATOR = new Object();

    private static final LexGrammar lexGrammar;
    
    static {
        CharSetFactory csf = new CharSetFactory();
        CharSet digit = csf.createCharSet("digit").addRange('0','9');
        CharSet idStart = csf.createCharSet("idStart").addRange('a','z').addRange('A', 'Z');
        CharSet idOther = csf.createCharSet("idOther").add(idStart).add(digit);
        CharSet whiteSpace = csf.createCharSet("whitespace").add(" \t\n\r");
        
        TokenFactory keywordFactory = KeywordFactory.keywordOrUnknown(MIN, MAX);
        Lex digits = repeat(aChar(digit),1); 
        Lex sign = choice(aChar('+'),aChar('-'));
        Lex signedInteger = seq(opt(sign), digits);
        Lex exponentIndicator = choice(aChar('e'),aChar('E'));
        Lex exponent =  seq(exponentIndicator, signedInteger);
        Lex integerPart = digits;
        Lex fractionPart = digits;
        Lex significand = choice(
                seq(integerPart, opt(seq(aChar('.'),opt(fractionPart)))),
                seq(aChar('.'), fractionPart));
        Lex bigDecimal = make(seq(significand, opt(exponent)),NumberToken.FACTORY);
        Lex keyword = make(seq(aChar(idStart),repeat(aChar(idOther))), keywordFactory);

        lexGrammar = new LexGrammar(seq(repeat(aChar(whiteSpace)),token(
                mapChoice(
                        keyword,
                        bigDecimal,
                        make(aChar('('), OPEN),
                        make(aChar(')'), CLOSE),
                        make(aChar('+'), PLUS),
                        make(aChar('-'), MINUS),
                        make(aChar('*'), STAR),
                        make(aChar('^'), EXP),
                        make(aChar('/'), DIV),
                        make(aChar('%'), MOD),
                        make(aChar(','), COMMA)
                ))));
    }
    
    private static ParseGrammar grammar;
    
    static {
        // Expression grammar
        SeqRule expression = new SeqRule("expression");  // forward
        Rule number = NumberToken.TYPE_RULE;
        Rule signedNumber = RuleMethods.choice(
                RuleMethods.seq(MINUS, RuleMethods.save(NEG_NUMBER, number)),
                RuleMethods.seq(RuleMethods.opt(PLUS), RuleMethods.save(NUMBER, number)));
        Rule functionOp = RuleMethods.save(OPERATOR, RuleMethods.choice(MAX,MIN));
        Rule function = RuleMethods.call(RuleMethods.seq(functionOp, OPEN, expression, COMMA, expression, CLOSE));
        Rule primary = RuleMethods.choice(signedNumber, function, RuleMethods.seq(OPEN, expression, CLOSE)); 
        Rule exponentiationOp = RuleMethods.save(OPERATOR, EXP);
        Rule factor  = RuleMethods.seq("factor", primary, RuleMethods.repeat(RuleMethods.call(RuleMethods.seq(exponentiationOp, primary))));
        Rule multiplicativeOp = RuleMethods.save(OPERATOR, RuleMethods.choice(STAR, DIV, MOD));
        Rule term  = RuleMethods.seq("term", factor, RuleMethods.repeat(RuleMethods.call(RuleMethods.seq(multiplicativeOp, factor))));
        Rule additiveOp = RuleMethods.save(OPERATOR, RuleMethods.choice(PLUS,MINUS));
        expression.seq(term, RuleMethods.repeat(RuleMethods.call(RuleMethods.seq(additiveOp, term))));
        grammar = new ParseGrammar(RuleMethods.seq("grammar", RuleMethods.start(), expression, RuleMethods.end()));
        List<String> errors = grammar.check();
        if (errors.size() > 0)
            throw new GrammarException(errors.size() + " errors in grammar starting with " + errors.get(0));

     }
    
    public static String evaluate(String text) {
        return evaluate(text, false);
    }
    
    public static String evaluate(String text, boolean debug) {
        Evaluator evaluator = new Evaluator();
        CharSource cs = new StringCharSource(text);
        Lexer lexer;
        Parser parser;
        String result;
        if (debug) {
            lexer = new DebugLexer(lexGrammar, new DebugCharSource(cs));
            parser = new DebugParser(grammar, lexer, evaluator);
        }
        else {
            lexer = new SoftLexer(lexGrammar, cs);
            parser = new SoftParser(grammar, lexer, evaluator);
        }
        
        try {
            parser.parse();
            result = "" + evaluator.execute();
        }
        catch (LexException e) {
            result = "Lex Error: " + e.getMessage();
        }
        catch (ParseException e) {
            result = "Parse Error: " + e.getMessage();
        }
        
        if (log.isDebugEnabled()) {
            log.debug("result " + result);
        }
        return result;
    }
}
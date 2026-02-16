package riverbed.jelan.test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.DebugCharSource;
import riverbed.jelan.lexer.DebugLexer;
import riverbed.jelan.lexer.ErrorToken;
import riverbed.jelan.lexer.LexException;
import riverbed.jelan.lexer.StringCharSource;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.softlexer.CharSetLex;
import riverbed.jelan.lexer.softlexer.Lex;
import riverbed.jelan.lexer.softlexer.LexGrammar;
import riverbed.jelan.lexer.softlexer.MappedChoiceLex;
import riverbed.jelan.lexer.softlexer.SoftLexer;
import riverbed.jelan.parser.ParseException;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.softparser.DebugParser;
import riverbed.jelan.parser.softparser.ParseGrammar;
import riverbed.jelan.parser.softparser.SoftParser;
import riverbed.jelan.parser.standardtokens.StringToken;

public class ErrorTest {
	
    protected LexGrammar lexGrammar = SqlGrammar.makeSqlLexGrammar();
    protected ParseGrammar grammar = SqlGrammar.makeSqlGrammar();
    protected DebugHandler myHandler = new DebugHandler(); 

	@Test
    public void testLex() {
        
        Lex lex = new CharSetLex('a');
        assertEquals("CharSetLex", lex.toString());
    }

	@Test
    public void testUnknownToken() {
        String q = "select person:name, person.age from personTable person where person.id = 123456";
        try {
            Parser parser = new SoftParser(grammar, new SoftLexer(lexGrammar, q), myHandler);
            parser.parse();
            fail("ParseException expected");
        }
        catch(ParseException e) {
            assertEquals("Required token identifier('from') not found, scanning ':' at 13", e.getMessage());
        }
        
    }
    
	@Test
    public void testParseException() {
        String q = "select test test2, test3.four from table x, table2 y where .name like 'snoopy'";
        try {
            CharSource cs = new DebugCharSource(new StringCharSource(q));
            Parser parser = new DebugParser(grammar, new DebugLexer(lexGrammar, cs), myHandler);
            parser.parse();
            fail("ParseException expected");
        }
        catch(ParseException e) {
            assertEquals("Required token identifier('from') not found, scanning identifier('test2') at 12", e.getMessage());
        }
    }

	@Test
    public void testLexException() {
        try {
            new MappedChoiceLex(new CharSetLex(','), new CharSetLex(','));
            fail("LexException expected");
        }
        catch(LexException e) {
            assertEquals("Duplicate character in ChooseLex: ','", e.getMessage());
        }
    }

	@Test
    public void testLexExceptionThrowable() {
        try {
            Throwable t = new RuntimeException("Test Ex");
            throw new LexException("has throwable", t);
        }
        catch(LexException e) {
            assertEquals("has throwable", e.getMessage());
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof RuntimeException);
            assertEquals("Test Ex",e.getCause().getMessage());
        }
    }
    
	@Test
    public void testBadString1() {
        CharSource cs = new StringCharSource("\"");
        cs.startSaving();
        while (!cs.finished()) cs.consume();
        Token t = StringToken.FACTORY.makeToken(cs);
        assertTrue(t instanceof ErrorToken);
        assertEquals("error(Invalid string: \")", t.toString());
    }

	@Test
    public void testGoodString1() {
        CharSource cs = new StringCharSource("\"\"");
        cs.startSaving();
        while (!cs.finished()) cs.consume();
        Token t = StringToken.FACTORY.makeToken(cs);
        assertEquals("", ((StringToken)t).stringValue());
    }
}

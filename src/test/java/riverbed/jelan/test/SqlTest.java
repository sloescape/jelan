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

import static org.junit.jupiter.api.Assertions.*;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.DebugCharSource;
import riverbed.jelan.lexer.DebugLexer;
import riverbed.jelan.lexer.LexException;
import riverbed.jelan.lexer.StringCharSource;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.UnknownToken;
import riverbed.jelan.lexer.softlexer.CharSetLex;
import riverbed.jelan.lexer.softlexer.Lex;
import riverbed.jelan.lexer.softlexer.LexGrammar;
import riverbed.jelan.lexer.softlexer.LexVisitor;
import riverbed.jelan.lexer.softlexer.MakeLex;
import riverbed.jelan.lexer.softlexer.MappedChoiceLex;
import riverbed.jelan.lexer.softlexer.SoftLexer;
import riverbed.jelan.parser.ParseException;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.softparser.DebugParser;
import riverbed.jelan.parser.softparser.ParseGrammar;
import riverbed.jelan.parser.softparser.ParseHandler;
import riverbed.jelan.parser.softparser.RuleMethods;
import riverbed.jelan.parser.softparser.SoftParser;
import riverbed.jelan.parser.standardtokens.NumberToken;
import riverbed.jelan.parser.standardtokens.SpecialToken;

public class SqlTest extends AbstractTests {

    /** Destination for all log output */
    private static final Log log = LogFactory.getLog(SqlTest.class);

    protected LexGrammar lexGrammar;
    protected ParseGrammar grammar;
    protected DebugHandler myHandler = new DebugHandler(); 
    
    protected ParseHandler nullHandler = new ParseHandler() {
        public void endCall(Object marker, boolean b) { }
        public void startCall(Object marker) { }
        public void saveToken(Object key, Token token) { }
    };

    @BeforeEach
    public void setUp() {
        // Construct lexer
        lexGrammar = SqlGrammar.makeSqlLexGrammar();
        
        // Construct grammar
        grammar = SqlGrammar.makeSqlGrammar();
    }

    public Parser sql(String query) {
        CharSource cs = new DebugCharSource(new StringCharSource(query));
        Parser parser = new DebugParser(grammar, new DebugLexer(lexGrammar, cs), myHandler);
        parser.parse();
        return parser;
    
    }
    
	@Test
    public void testSimple() {
        String q = "select test from table x where x.name like 'snoopy'";
        Parser parser = sql(q);
        assertTrue(Token.END_TOKEN.matches(parser.currentToken()));
        RuleMethods.END_RULE.require(parser);
        assertEquals(7, myHandler.size());
        assertEquals("Column: columnOrTableName=identifier('test')", myHandler.get(0));
        assertEquals("From spec: tableId=identifier('x'),tableName=identifier('table')", myHandler.get(1));
        assertEquals("Expression: ", myHandler.get(2));
        assertEquals("Term: ", myHandler.get(3));
        assertEquals("Term2: ", myHandler.get(4));
        assertEquals("Factor: ", myHandler.get(5));
        assertEquals("Condition: columnName=identifier('name'),operator=identifier('like'),tableIdentifier=identifier('x'),value=string('snoopy')", myHandler.get(6));
    }
    
	@Test
    public void testGeq() {
        String q = "select test from table x where x.number >= 17";
        sql(q);
        assertEquals(7, myHandler.size());
        assertEquals("Column: columnOrTableName=identifier('test')", myHandler.get(0));
        assertEquals("From spec: tableId=identifier('x'),tableName=identifier('table')", myHandler.get(1));
        assertEquals("Expression: ", myHandler.get(2));
        assertEquals("Term: ", myHandler.get(3));
        assertEquals("Term2: ", myHandler.get(4));
        assertEquals("Factor: ", myHandler.get(5));
        assertEquals("Condition: columnName=identifier('number'),operator=special('>='),tableIdentifier=identifier('x'),value=number(17)", myHandler.get(6));
        
    }
    
	@Test
    public void testDocStatement() {
        String text = "select person.name, person.age from personTable person where person.id = 123456";
        sql(text);
    }

	@Test
    public void testComplex() {
        String q = "select test, test2, test3.four from table x, table2 y where y.name like 'snoopy'";
        sql(q);
    }
    
	@Test
    public void testComplexExpress() {
        String q = "select x from table y where ((( y.string='ABC-123' AND y.text = 'ABCDEF%') "+
            " OR (y.pred<>'zz' AND y.size > 3 AND y.size < 10000) OR " +
            "x.street='Old Kent Road' AND " +
            "(x.area = 'London' OR y.date < '14/09/2006')) " +
            "AND z.newsDate = '15/09/2006')";
        sql(q);
    }

	@Test
    public void testNamedExpression() {
        String q = "select x from table y where ((( x.string='ABC-123' AND x.text = 'ABCDEF%') "+
            " OR (y.pred<>'zz' AND y.size > 3 AND y.size < 10000) OR " +
            "x.street='Old Kent Road' AND " +
            "(x.area = 'London' OR y.date < '14/09/2006')) " +
            "AND z.newsDate = '15/09/2006')";
        sql(q);
    }
    
	@Test
    public void testError() {
        String q = "select test test2, test3.four from table x, table2 y where y.name like 'snoopy'";
        ErrorList errors = new ErrorList();
        Parser parser = new SoftParser(grammar, new SoftLexer(lexGrammar, q), myHandler, errors);
        parser.parse();
        assertEquals(1, errors.count());
        assertEquals("Required token identifier('from') not found, scanning identifier('test2') at 12",errors.get(0));
    }

	@Test
    public void testDebugError() {
        String q = "select test test2, test3.four from table x, table2 y where y.name like 'snoopy'";
        ErrorList errors = new ErrorList();
        CharSource cs = new DebugCharSource(new StringCharSource(q));
        Parser parser = new SoftParser(grammar, new DebugLexer(lexGrammar, cs), myHandler, errors);
        parser.parse();
        assertEquals(1, errors.count());
        assertEquals("Required token identifier('from') not found, scanning identifier('test2') at 12",errors.get(0));
    }

	@Test
    public void test2Errors() {
        String q = "select test test2, test3.four from table x, table2 y where .name like 'snoopy'";
        ErrorList errors = new ErrorList();
        Parser parser = new SoftParser(grammar, new SoftLexer(lexGrammar, q), myHandler, errors);
        parser.parse();
        assertEquals(2, errors.count());
        assertEquals("Required token identifier('from') not found, scanning identifier('test2') at 12",errors.get(0));
        assertEquals("unexpected token in expression, scanning special('.') at 59",errors.get(1));
    }

	@Test
    public void testLex() {
        Lex lex = new CharSetLex('a');
        assertEquals("CharSetLex", lex.toString());
    }

	@Test
    public void testTokenEquality() {
        assertEquals(new NumberToken("123"), new NumberToken("123"));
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
        
        Token t = new UnknownToken("333");
        assertTrue(new UnknownToken("333").equals(t));
        assertFalse(new UnknownToken("332").equals(t));
        assertFalse(new NumberToken("332").equals(t));

        assertTrue(new UnknownToken("333").matches(t));
        assertFalse(new UnknownToken("332").matches(t));
        assertFalse(new NumberToken("332").matches(t));
        assertEquals("'333'", t.toString());
    }
    
	@Test
    public void testParseException() {
        String q = "select test test2, test3.four from table x, table2 y where .name like 'snoopy'";
        try {
            sql(q);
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
    public void testReceive() {
        final MakeLex lex = new MakeLex(new MappedChoiceLex(new MappedChoiceLex(new CharSetLex('a'))),new SpecialToken("a"));
        final LexVisitor visitorMock = mocks.createMock(LexVisitor.class);
        visitorMock.visitMakeLex(lex);
        mocks.replayAll();

        lex.accept(visitorMock);
        assertFalse(lex.mayBeEmpty());
    }

	@Test
    public void testRepeated() {
        String q = "select x from table y where ((( x.string='ABC-123' AND x.text = 'ABCDEF%') "+
            " OR (y.pred<>'zz' AND y.size > 3 AND y.size < 10000) OR " +
            "x.street='Old Kent Road' AND " +
            "(x.area = 'London' OR y.date < '14/09/2006')) " +
            "AND z.newsDate = '15/09/2006')";
        
        final int count = log.isDebugEnabled() ? 10 : 1000;
        new SoftParser(grammar, new SoftLexer(lexGrammar, q), nullHandler).parse();
        long minLoopTime = Long.MAX_VALUE;
        long time = System.nanoTime();
        long old = time;
        for (int i=0; i < count; i++) {
            new SoftParser(grammar, new SoftLexer(lexGrammar, q), nullHandler).parse();
            long loopTime = -old + (old = System.nanoTime());
            if (loopTime < minLoopTime)
                minLoopTime = loopTime;
        }
        time = System.nanoTime() - time;
        log.info(count + " evaluations took " + time/1000000 +
                " millis, min loop time = " + minLoopTime/1000 + " micros" );
    }

}

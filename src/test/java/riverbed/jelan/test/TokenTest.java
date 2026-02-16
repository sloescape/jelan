package riverbed.jelan.test;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.ErrorToken;
import riverbed.jelan.lexer.StringCharSource;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.lexer.UnknownToken;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.Rule.Match;
import riverbed.jelan.parser.softparser.RuleMethods;
import riverbed.jelan.parser.softparser.TokenTypeRule;
import riverbed.jelan.parser.standardtokens.DoubleNumberToken;
import riverbed.jelan.parser.standardtokens.FloatNumberToken;
import riverbed.jelan.parser.standardtokens.IdentifierToken;
import riverbed.jelan.parser.standardtokens.IntNumberToken;
import riverbed.jelan.parser.standardtokens.KeywordFactory;
import riverbed.jelan.parser.standardtokens.KeywordToken;
import riverbed.jelan.parser.standardtokens.LongNumberToken;
import riverbed.jelan.parser.standardtokens.NumberToken;
import riverbed.jelan.parser.standardtokens.SpecialToken;
import riverbed.jelan.parser.standardtokens.StringToken;

public class TokenTest extends AbstractTests {

    private CharSource makeCharSource(String token) {
        CharSource cs = new StringCharSource(token);
        cs.startSaving();
        while (!cs.finished()) cs.consume();
        return cs;
    }
    
    @Test
    public void testAbstractTokenNullText() {
        try {
            new NumberToken(null);
            fail("Exception expected");
        }
        catch(IllegalArgumentException e) {
            assertEquals("Token text may not be null", e.getMessage());
        }
    }
    
    @Test
    public void testAbstractTokenEmptyText() {
        try {
            new NumberToken("");
            fail("Exception expected");
        }
        catch(IllegalArgumentException e) {
            assertEquals("Token text may not be empty", e.getMessage());
        }
    }   
    
    @Test
    public void testDoubleNumberTokenErr1() {
        CharSource cs = makeCharSource("a");
        Token t = DoubleNumberToken.FACTORY.makeToken(cs);
        assertEquals("a", ((ErrorToken)t).getText());
        assertEquals("Double format error: For input string: \"a\"", ((ErrorToken)t).getError());
    }

    @Test
    public void testDoubleNumberToken() {
        DoubleNumberToken d1 = new DoubleNumberToken("1234567890");
        DoubleNumberToken d2 = new DoubleNumberToken("11234567890");
        assertTrue(new DoubleNumberToken("1234567890").equals(d1));
        assertTrue(new DoubleNumberToken("1234567890.0").equals(d1));
        assertTrue(d1.equals(d1));
        assertFalse(d1.equals(d2));
        assertFalse(d1.equals(null));
        
        assertTrue(new DoubleNumberToken("1234567890").matches(d1));
        assertTrue(new DoubleNumberToken("1234567890.0").matches(d1));
        assertTrue(d1.matches(d1));
        assertFalse(d1.matches(d2));
        assertFalse(d1.matches((Token)null));
        
        assertTrue(new DoubleNumberToken("1234567890").hashCode() == d1.hashCode());
        assertEquals("double(1234567890)", d1.toString());
        assertTrue(d1.doubleValue() == 1234567890.);
        assertNotEquals(d1, new IntNumberToken("1234567890"));
    }

    public void testIntNumberTokenErr1() {
        CharSource cs = makeCharSource("12345678911");
        Token t = IntNumberToken.FACTORY.makeToken(cs);
        assertEquals("12345678911", ((ErrorToken)t).getText());
        assertEquals("Integer format error: For input string: \"12345678911\"", ((ErrorToken)t).getError());
    }

    @Test
    public void testIntNumberToken() {
        IntNumberToken i1 = new IntNumberToken("1234567890");
        IntNumberToken i2 = new IntNumberToken("234567890");
        assertTrue(new IntNumberToken("1234567890").equals(i1));
        assertFalse(i1.equals(i2));
        
        assertTrue(new IntNumberToken("1234567890").matches(i1));
        assertFalse(i1.matches(i2));
        
        assertTrue(new IntNumberToken("1234567890").hashCode() == i1.hashCode());
        assertEquals("integer(1234567890)", i1.toString());
        assertTrue(i1.intValue() == 1234567890);
        assertNotEquals(i1, new LongNumberToken("1234567890"));
    }

    @Test
    public void testLongNumberTokenErr1() {
        CharSource cs = makeCharSource("12345678911d");
        Token t = LongNumberToken.FACTORY.makeToken(cs);
        assertEquals("12345678911d", ((ErrorToken)t).getText());
        assertEquals("Long format error: For input string: \"12345678911d\"", ((ErrorToken)t).getError());
    }

    @Test
    public void testLongNumberToken() {
        LongNumberToken l1 = new LongNumberToken("1234567890");
        LongNumberToken l2 = new LongNumberToken("234567890");
        assertTrue(new LongNumberToken("1234567890").equals(l1));
        assertFalse(l1.equals(l2));
        
        assertTrue(new LongNumberToken("1234567890").matches(l1));
        assertFalse(l1.matches(l2));
        
        assertTrue(new LongNumberToken("1234567890").hashCode() == l1.hashCode());
        assertEquals("long(1234567890)", l1.toString());
        assertTrue(l1.longValue() == 1234567890l);
        assertTrue(l1.equals(l1));
        assertFalse(l1.equals(null));
        assertNotEquals(l1, new IntNumberToken("1234567890"));
    }

    @Test
    public void testFloatNumberTokenErr1() {
        CharSource cs = makeCharSource("xx");
        Token t = FloatNumberToken.FACTORY.makeToken(cs);
        assertEquals("xx", ((ErrorToken)t).getText());
        assertEquals("Float format error: For input string: \"xx\"", ((ErrorToken)t).getError());
    }

    @Test
    public void testFloatNumberToken() {
        FloatNumberToken f1 = new FloatNumberToken("1234567890");
        FloatNumberToken f2 = new FloatNumberToken("11234567890");
        assertTrue(new FloatNumberToken("1234567890").equals(f1));
        assertTrue(new FloatNumberToken("1234567890.0").equals(f1));
        assertFalse(f1.equals(f2));
        
        assertTrue(new FloatNumberToken("1234567890").matches(f1));
        assertTrue(new FloatNumberToken("1234567890.0").matches(f1));
        assertFalse(f1.matches(f2));
        
        assertTrue(new FloatNumberToken("1234567890").hashCode() == f1.hashCode());
        assertEquals("float(1234567890)", f1.toString());
        assertTrue(f1.equals(f1));
        assertTrue(f1.floatValue() == 1234567890f);
        assertNotEquals(f1, new IntNumberToken("1234567890"));
    }
    
    @Test
    public void testNumberTokenErr1() {
        CharSource cs = makeCharSource("a");
        Token t = NumberToken.FACTORY.makeToken(cs);
        assertEquals("a", ((ErrorToken)t).getText());
        assertEquals("Invalid number format: a", ((ErrorToken)t).getError());
    }

    @Test
    public void testNumberToken() {
        NumberToken n1 = new NumberToken("1234567890");
        NumberToken n2 = new NumberToken("11234567890");
        assertTrue(new NumberToken("1234567890").equals(n1));
        assertFalse(new NumberToken("1234567890.0").equals(n1));
        assertFalse(n1.equals(n2));
        
        assertTrue(new NumberToken("1234567890").matches(n1));
        assertTrue(new NumberToken("1234567890.0").matches(n1));
        assertFalse(n1.matches(n2));
        
        assertTrue(new NumberToken("1234567890").hashCode() == n1.hashCode());
        assertEquals("number(1234567890)", n1.toString());
        assertTrue(n1.equals(n1));
        assertTrue(n1.bigDecimal().equals(new BigDecimal("1234567890")));
        assertNotEquals(n1, new IntNumberToken("1234567890"));
    }

    @Test
    public void testIdentifierToken() {
        IdentifierToken i1 = new IdentifierToken("abcdef");
        IdentifierToken i2 = new IdentifierToken("abcdefg");
        assertTrue(new IdentifierToken("abcdef").equals(i1));
        assertTrue(new IdentifierToken("ABcdEF").equals(i1));
        assertFalse(i1.equals(i2));
        
        assertTrue(new IdentifierToken("abcdef").matches(i1));
        assertTrue(new IdentifierToken("ABcdEF").matches(i1));
        assertFalse(i1.matches(i2));
        
        assertTrue(new IdentifierToken("abcdef").hashCode() == i1.hashCode());
        assertTrue(new IdentifierToken("ABcdEf").hashCode() == i1.hashCode());
        
        assertEquals("identifierTokenFactory", IdentifierToken.FACTORY.toString());
        assertEquals("identifier('abcdef')", i1.toString());
        assertTrue(i1.equals(i1));
        assertNotEquals(i1, new IntNumberToken("1234567890"));
    }

    @Test
    public void testErrorToken() {
        ErrorToken e1 = new ErrorToken("abcdef", "error1");
        ErrorToken e2 = new ErrorToken("abcdefg", "error2");
        assertTrue(new ErrorToken("abcdef", "error1").equals(e1));
        assertTrue(e1.equals(e1));
        assertFalse(e1.equals(e2));
        assertEquals("error(error1)", e1.toString());
        assertNotEquals(e1, new IntNumberToken("1234567890"));
        assertFalse(e1.equals(null));
        
        assertTrue(new ErrorToken("abcdef", "error1").matches(e1));
        assertTrue(e1.matches(e1));
        assertFalse(e1.matches(e2));
        assertFalse(e1.matches(null));
        assertFalse(e1.matches(new IntNumberToken("1234567890")));
        
        assertTrue(new ErrorToken("abcdef", "error1").hashCode() == e1.hashCode());
        
    }

    @Test
    public void testKeywordToken() {
        KeywordToken k1 = new KeywordToken("keyword1");
        KeywordToken k2 = new KeywordToken("keyword2");
        TokenFactory f = KeywordFactory.keywordOrIdentifier(k1, k2);
        CharSource cs = makeCharSource("keyword1");

        assertTrue(f.makeToken(cs).equals(k1));
        assertTrue(f.makeToken(cs) == k1);
        assertFalse(k1.equals(k2));
        
        assertTrue(f.makeToken(cs).matches(k1));
        assertFalse(k1.matches(k2));
        
        assertEquals("keyword('keyword1')", k1.toString());
        assertTrue(k1.equals(k1));
        assertNotEquals(k1, new IntNumberToken("1234567890"));
    }
    
    @Test
    public void testKeywordFactoryMatches1() {
        final Parser parserMock = mocks.createMock(Parser.class);
        expect(parserMock.matchesClass(KeywordToken.class)).andReturn(false);
        mocks.replayAll();
        
        Rule rule = new TokenTypeRule(KeywordToken.class);
        Match m = rule.matches(parserMock);
        assertEquals(Match.UNMATCHED, m);
    }
    
    @Test
    public void testKeywordFactoryRequire1() {
        final Parser parserMock = mocks.createMock(Parser.class);
        final Rule rule = new TokenTypeRule(KeywordToken.class);
        expect(parserMock.currentToken()).andReturn(new KeywordToken("token"));
        expect(parserMock.currentLocation()).andReturn(1);
        expect(parserMock.matchesClass(KeywordToken.class)).andReturn(true);
        expect(parserMock.nextToken()).andReturn(Token.END_TOKEN);
        mocks.replayAll();
        
        Match m = rule.require(parserMock);
        assertEquals(Match.MATCHED, m);
    }
    
    @Test
    public void testKeywordFactoryRequire2() {
        final Parser parserMock = mocks.createMock(Parser.class);
        final Rule rule = new TokenTypeRule(KeywordToken.class);
        KeywordToken token = new KeywordToken("token");
		expect(parserMock.currentToken()).andReturn(token);
        expect(parserMock.currentLocation()).andReturn(1);
        expect(parserMock.matchesClass(KeywordToken.class)).andReturn(false);
        parserMock.error(eq("jelan.parseError.tokenTypeRequired"), eq("{2} expected, scanning {3} at {4}"), eq(rule), eq(token), eq(1));
        mocks.replayAll();
        
        Match m = rule.require(parserMock);
        assertEquals(Match.UNMATCHED, m);
    }
    
    @Test
    public void testNumberTokenEquality() {
        assertEquals(new NumberToken("123"), new NumberToken("123"));
        assertNotEquals(new NumberToken("123"), new NumberToken("124"));
        assertNotEquals(new NumberToken("123"), new IntNumberToken("123"));
    }
    
    @Test
    public void testStringToken() {
        CharSource cs = makeCharSource("'string'");
        Token t = StringToken.FACTORY.makeToken(cs);
        assertTrue(t.equals(new StringToken("'string'")));
        assertTrue(t.hashCode() == new StringToken("'string'").hashCode());
        assertTrue(t.equals(t));
        assertTrue(((StringToken)t).stringValue().equals("string"));
        assertTrue(t.matches(new StringToken("'string'")));
        assertFalse(t.matches(new StringToken("'strings'")));
        assertFalse(t.matches(new IdentifierToken("'string'")));
        assertTrue(new StringToken("'ab\\tddd'").stringValue().equals("ab\tddd"));
        assertTrue(new StringToken("'ab\\tdd\\r'").stringValue().equals("ab\tdd\r"));
        assertEquals(new StringToken("'ab\"ddd'").stringValue(), "ab\"ddd");
    }
    
    @Test
    public void testStringTokenError() {
        CharSource cs = makeCharSource("\"\\\"");
        Token t = StringToken.FACTORY.makeToken(cs);
        assertTrue(t instanceof ErrorToken);
        assertEquals("error(Invalid escape sequence in string: \"\\\")", t.toString());
        cs = makeCharSource("'\\j'");
        t = StringToken.FACTORY.makeToken(cs);
        assertTrue(t instanceof ErrorToken);
        assertEquals("error(Invalid escape character in string: '\\j')", t.toString());
        cs = makeCharSource("'aa\\aa'");
        t = StringToken.FACTORY.makeToken(cs);
        assertTrue(t instanceof ErrorToken);
        assertEquals("error(Invalid escape character in string: 'aa\\aa')", t.toString());
    }
    
    @Test
    public void testSpecialToken() {
        CharSource cs = makeCharSource("!");
        Token t = SpecialToken.FACTORY.makeToken(cs);

        assertTrue(t.equals(t));
        assertTrue(new SpecialToken("!").equals(t));
        assertFalse(new SpecialToken("%").equals(t));
        assertFalse(new IdentifierToken("!").equals(t));

        assertTrue(t.matches(t));
        assertTrue(new SpecialToken("!").matches(t));
        assertFalse(new SpecialToken("%").matches(t));
        assertFalse(new IdentifierToken("!").matches(t));
        assertEquals("special('!')", t.toString());
        assertFalse(t.equals(new IntNumberToken("1234567890")));
   }
    
    @Test
    public void testUnknownEq() {
        Token t = new UnknownToken("333");
        assertTrue(new UnknownToken("333").equals(t));
        assertFalse(new UnknownToken("332").equals(t));
        assertFalse(new NumberToken("332").equals(t));
        assertTrue(new UnknownToken("333").matches(t));
        assertFalse(new UnknownToken("332").matches(t));
        assertFalse(new NumberToken("332").matches(t));
        assertEquals("'333'", t.toString());
        assertTrue(t.matches(t));
        assertFalse(t.matches(null));
        assertFalse(t.matches(new IntNumberToken("1234567890")));
    }
    
    @Test
    public void testEnd() {
        Token t = Token.END_TOKEN;
        assertTrue(t.equals(Token.END_TOKEN));
        assertFalse(t.equals(Token.START_TOKEN));
        assertEquals("", t.getText());
        assertEquals("<end>",t.toString());
        assertFalse(t.equals(new IntNumberToken("1234567890")));

        assertTrue(t.matches(Token.END_TOKEN));
        assertFalse(t.matches(Token.START_TOKEN));
        assertEquals("", t.getText());
        assertEquals("<end>",t.toString());
        assertFalse(t.matches(new IntNumberToken("1234567890")));
    }
    
    @Test
    public void testStart() {
        Token t = Token.START_TOKEN;
        assertTrue(t.equals(Token.START_TOKEN));
        assertTrue(t.equals(t));
        assertFalse(t.equals(null));
        assertFalse(t.equals(Token.END_TOKEN));
        assertEquals("", t.getText());
        assertEquals("<start>",t.toString());
        assertFalse(t.equals(new IntNumberToken("1234567890")));
    }
    
    @Test
    public void testStartRuleRequire1() {
        final Parser parserMock = mocks.createMock(Parser.class);
        expect(parserMock.stepToken(Token.START_TOKEN)).andReturn(true);
        mocks.replayAll();
        
        RuleMethods.start().require(parserMock);
    }
    
    @Test
    public void testStartRuleRequire2() {
        final Parser parserMock = mocks.createMock(Parser.class);
        expect(parserMock.stepToken(Token.START_TOKEN)).andReturn(false);
        parserMock.error(eq("jelan.parseError.startExpected"), eq("Start of input expected"), eq(RuleMethods.start()));
        mocks.replayAll();
        
        RuleMethods.start().require(parserMock);
    }
    
    @Test
    public void testStartRuleMatch1() {
        final Parser parserMock = mocks.createMock(Parser.class);
        expect(parserMock.stepToken(Token.START_TOKEN)).andReturn(true);
        mocks.replayAll();
        
        Match m = RuleMethods.start().matches(parserMock);
        assertEquals(Match.MATCHED, m);
    }
    
    @Test
    public void testStartRuleMatch2() {
        final Parser parserMock = mocks.createMock(Parser.class);
        expect(parserMock.stepToken(Token.START_TOKEN)).andReturn(false);
        mocks.replayAll();
        
        Match m = RuleMethods.start().matches(parserMock);
        assertEquals(Match.UNMATCHED, m);
    }
}

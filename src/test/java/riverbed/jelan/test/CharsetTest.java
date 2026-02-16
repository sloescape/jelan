/* 
 *  Java Embedded Language Analyzer(JELAN)
 *
 *  Copyright (C) 2008 Steve Potter (sloescape AT gmail.com)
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

import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

import riverbed.jelan.lexer.CharacterVisitor;
import riverbed.jelan.lexer.charset.CharSet;
import riverbed.jelan.lexer.charset.CharSetFactory;
import riverbed.jelan.lexer.charset.SingleCharSet;
import riverbed.jelan.lexer.charset.StringCharSet;

public class CharsetTest extends AbstractTests {

	@Test
    public void testStringReceive() {
        CharSet chars = new StringCharSet("abc");
        CharacterVisitor visitorMock = mocks.createMock(CharacterVisitor.class);
        visitorMock.visit('a');
        visitorMock.visit('b');
        visitorMock.visit('c');
        mocks.replayAll();
        
        chars.receive(visitorMock);
        assertTrue(chars.contains('a'));
    }
    
	@Test
    public void testStringCharset() {
        mocks.replayAll();

        CharSet chars = new StringCharSet("1234567890");
        CharSet chars2 = new StringCharSet("abc");
        assertEquals("StringCharSet('1234567890')", chars.toString());
        assertTrue(chars.contains('0'));
        assertTrue(chars.contains('5'));
        assertFalse(chars.contains('a'));
        assertFalse(chars.contains(':'));
        try {
            chars.add('x');
            fail("LexException expected");
        } catch(UnsupportedOperationException e) {  }
        try {
            chars.add(chars2);
            fail("LexException expected");
        } catch(UnsupportedOperationException e) {  }
        try {
            chars.add("!�$");
            fail("LexException expected");
        } catch(UnsupportedOperationException e) {  }
        try {
            chars.addRange('a', 'f');
            fail("LexException expected");
        } catch(UnsupportedOperationException e) {  }
    }
    
	@Test
    public void testSingleCharset() {
        mocks.replayAll();

        CharSet aChar = new SingleCharSet('%');
        CharSet aChar2 = new SingleCharSet('\t');
        assertTrue(aChar.contains('%'));
        assertFalse(aChar.contains('5'));
        assertFalse(aChar.contains('a'));
        assertFalse(aChar.contains(':'));
        assertEquals("SingleCharSet('%')",aChar.toString());
        assertFalse(aChar2.contains('%'));
        assertTrue(aChar2.contains('\t'));
        assertEquals("SingleCharSet('\\t')",aChar2.toString());
    }
        
    
	@Test
    public void testMultipleCharsets() {
        mocks.replayAll();

        int i;
        final int MAX = 35;
        CharSetFactory csf = new CharSetFactory();
        CharSet[] ca = new CharSet[MAX];
        for (i=0; i < MAX; i++) {
            ca[i] = csf.createCharSet("charset " + i).add((char)(i+1));
        }
        
        for (i=0; i < MAX; i++) {
            assertTrue(ca[i].contains((char)(i +1)));
            assertFalse(ca[i].contains((char)(i)));
            assertFalse(ca[i].contains((char)(i+2)));
        }

    }

	@Test
    public void testHighChars() {
        mocks.replayAll();

        CharSetFactory csf = new CharSetFactory();
        CharSet cs = csf.createCharSet("charset").addRange('a','z');
        cs.add('\uffff');
        
        assertEquals("SparseCharSet(charset)", cs.toString());
        assertTrue(cs.contains('a'));
        assertTrue(cs.contains('\uffff'));
        assertFalse(cs.contains('0'));
        assertFalse(cs.contains('\ufffe'));

    }

}

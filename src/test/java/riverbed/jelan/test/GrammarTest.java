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

import java.util.List;

import org.junit.jupiter.api.Test;

import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.ChoiceRule;
import riverbed.jelan.parser.softparser.OptRule;
import riverbed.jelan.parser.softparser.ParseGrammar;
import riverbed.jelan.parser.softparser.SeqRule;
import riverbed.jelan.parser.standardtokens.IdentifierToken;

public class GrammarTest extends AbstractTests {

	@Test
    public void testRecursion() {
        SeqRule loop = new SeqRule("loop");
        loop.seq(loop); 
        ParseGrammar grammar = new ParseGrammar(loop);
        List<String> errors = grammar.check();
        assertEquals(1, errors.size());
        assertEquals("Rule loop recursion", errors.get(0));
    }

	@Test
    public void testDuplicateStartTokens() {
        Rule rule = new ChoiceRule(new IdentifierToken("a"),new IdentifierToken("a"));
        ParseGrammar grammar = new ParseGrammar(rule);
        List<String> errors = grammar.check();
        assertEquals(1, errors.size());
        assertEquals("Duplicate start token identifier('a')", errors.get(0));
    }

	@Test
    public void testDuplicateStartTokens2() {
        Rule rule = new SeqRule(
                new OptRule(new IdentifierToken("a")),
                new IdentifierToken("a"));
        ParseGrammar grammar = new ParseGrammar(rule);
        List<String> errors = grammar.check();
        assertEquals(1, errors.size());
        assertEquals("Duplicate start token identifier('a')", errors.get(0));
    }

	@Test
    public void testNonDuplicateStartTokens() {
        Rule rule = new SeqRule(
                new IdentifierToken("a"),
                new IdentifierToken("a"));
        ParseGrammar grammar = new ParseGrammar(rule);
        List<String> errors = grammar.check();
        assertEquals(0, errors.size());
    }

}

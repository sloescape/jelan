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
package riverbed.jelan.parser.softparser;

import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import riverbed.jelan.lexer.Token;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.RuleVisitor;


/**
 * An optimisation of the Choice rule for use when the child rules are all tokens.
 * A HashSet is used to test for a rule match rather that a linear search.  This
 * approach requires all token equals and hashcode methods to be correctly 
 * implemented.  
 */
public class TokenChoiceRule extends AbstractRule {

    private Set<Token> tokenSet = new HashSet<Token>();
    
    public TokenChoiceRule(Token[] tokens) {
        this("choice", tokens);
    }

    public TokenChoiceRule(String name, Token[] tokens) {
        super(name);
        for (Token t:tokens)
            tokenSet.add(t);
    }

    public Match matches(Parser parser) {
        if (tokenSet.contains(parser.currentToken())) {
            parser.nextToken();
            return Match.MATCHED;
        }
        return Match.UNMATCHED;
    }

    public Match require(Parser parser) {
        Match match = matches(parser); 
        if (match != Match.MATCHED)
            parser.error("jelan.parseError.missingRequired", "{2} expected", this);
                return match;
    }

    public void accept(RuleVisitor visitor) {
        visitor.visitTokenChoiceRule(this);
    }

    public Iterator<Token> getChildTokens() {
        return Collections.unmodifiableSet(tokenSet).iterator();
    }

}

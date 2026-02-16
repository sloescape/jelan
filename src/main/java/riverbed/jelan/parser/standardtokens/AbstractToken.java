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
package riverbed.jelan.parser.standardtokens;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.RuleVisitor;

/**
 * Base implementation of a token for use by a lexer and parser.
 * 
 * In addition to being a Token, an AbstractToken is also a TokenFactory and a
 * Rule. This allows for both lex and parse rules involving the token to be
 * specified succinctly.
 */
public abstract class AbstractToken implements Token, Rule, TokenFactory {

    protected final String text;

    public AbstractToken(String text) {
        if (text == null)
            throw new IllegalArgumentException("Token text may not be null");
        if (text.length() == 0)
            throw new IllegalArgumentException("Token text may not be empty");
        this.text = text;
    }

    /**
     * Implementation of Rule method to evaluate whether the rule is satisfied
     * by the current sequence of tokens in the parser. For a token this simply
     * matches this token with the current parser token.
     */
    public Match matches(Parser parser) {
        return parser.stepToken(this) ? Match.MATCHED : Match.UNMATCHED;
    }

    /**
     * Implementation of Rule method that requires an error to be reportied if
     * the rule is not satisfied by the current sequence of tokens in the
     * parser. For a token this simply requires that this token matches the
     * current parser token.
     */
    public Match require(Parser parser) {
        parser.require(this);
        return Match.MATCHED;
    }

    public Token makeToken(CharSource cs) {
        return this;
    }

    public String getText() {
        return text;
    }

    public void accept(RuleVisitor visitor) {
        visitor.visitTokenRule(this);
    }
}

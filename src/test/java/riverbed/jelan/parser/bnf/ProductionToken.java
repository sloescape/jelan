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

package riverbed.jelan.parser.bnf;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.TokenTypeRule;
import riverbed.jelan.parser.standardtokens.AbstractToken;

class ProductionToken extends AbstractToken {

    public ProductionToken(String text) {
        super(text);
    }

    public boolean matches(Token token) {
        if (this == token)
            return true;
          if (token == null || !token.getClass().equals(getClass()))
            return false;
          return this.text.equalsIgnoreCase(((ProductionToken)token).text);
    }
    
    public static final TokenFactory FACTORY = new TokenFactory() {
        public Token makeToken(CharSource cs) {
            return new ProductionToken(cs.getSaved());
        }
        public String toString() {
            return "productionTokenFactory";
        }
    };
    
    public static final Rule TYPE_RULE = new TokenTypeRule(ProductionToken.class);
    
    public String toString() {
        return getClass().getSimpleName() + "(" + text + ")";
    }
}
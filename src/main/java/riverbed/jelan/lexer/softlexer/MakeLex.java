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
package riverbed.jelan.lexer.softlexer;

import riverbed.jelan.lexer.Lexer;
import riverbed.jelan.lexer.TokenFactory;

/**
 * A Lex rule that will manufacture a token if a child rule matches.
 */  
public class MakeLex extends AbstractLex {

    private Lex lex;
    private TokenFactory factory;
    
    public MakeLex(Lex lex, TokenFactory factory) {
        this.lex = lex;
        this.factory = factory;
    }

    public Match matches(Lexer lexer) {
        Match match = lex.matches(lexer);
        if (match == Match.MATCHED && lexer.currentToken() == null) {
            lexer.setToken(factory.makeToken(lexer.charSource()));
        }
        return match;
    }

    public boolean mayBeEmpty() {
        return lex.mayBeEmpty();
    }

    public void accept(LexVisitor visitor) {
        visitor.visitMakeLex(this);
    }
    
    public Lex getChildLex() {
        return lex;
    }

}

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

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.Lexer;
import riverbed.jelan.lexer.UnknownToken;

/**
 * A Lex that initiates the saving of characters in the CharSource.
 * A TokenLex is required in the Lex graph somewhere above any MakeLex.  
 * Typically there is only a single token lex in a Lex graph.
 */
public class TokenLex extends AbstractLex {

    private Lex lex;

    public TokenLex(Lex lex) {
        this.lex = lex;
    }
    
    public Match matches(Lexer lexer) {
        CharSource cs = lexer.charSource();
        cs.startSaving();

        Match match = lex.matches(lexer);
        if (lexer.currentToken() == null && cs.hasSaved())
            lexer.setToken(UnknownToken.FACTORY.makeToken(cs));

        cs.stopSaving();
        return match;
    }

    public boolean mayBeEmpty() {
        return lex.mayBeEmpty();
    }

    public void accept(LexVisitor visitor) {
        visitor.visitTokenLex(this);
    }
    
    public Lex getChildLex() {
        return lex;
    }
    
}

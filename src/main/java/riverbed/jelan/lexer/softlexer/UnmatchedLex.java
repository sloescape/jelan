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

/**
 * A lex that inverts a child match, returning matched if the child does not match,
 * and unmatched if it matches.  Empty and failed matched from the child are 
 * returned directly.
 */
public class UnmatchedLex extends AbstractLex {

    private Lex lex;

    public UnmatchedLex(Lex lex) {
        this.lex = lex;
    }

    public void accept(LexVisitor visitor) {
        visitor.visitUnmatchedLex(this);
    }

    public Match matches(Lexer lexer) {
        Match match = lex.matches(lexer);
        switch (match) {
            case MATCHED:
                return Match.UNMATCHED;
            case UNMATCHED:
                return Match.MATCHED;
            default:
                break;
        }
        return match;
    }

    public boolean mayBeEmpty() {
        return lex.mayBeEmpty();
    }

    /**
     * @return
     */
    public Lex getChildLex() {
        return lex;
    }

}

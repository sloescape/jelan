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
 * Choose one Lex rule from a list of alternates.
 */
public class ChoiceLex extends AbstractLex {

    private Lex[] lexes;

    public ChoiceLex(Lex... lexes) {
        if (lexes == null || lexes.length < 1)
            throw new RuntimeException("At least one lex required");
        this.lexes = lexes;
    }

    public Match matches(Lexer lexer) {
        boolean emptySeen = false;
        for (Lex lex : lexes) {
            Match match = lex.matches(lexer);
            if (match == Match.MATCHED || match == Match.FAILED)
                return match;
            if (match == Match.EMPTY) 
                emptySeen = true;
        }
        return emptySeen ? Match.EMPTY : Match.UNMATCHED;
    }

    public boolean mayBeEmpty() {
        for (Lex lex : lexes) {
            if (lex.mayBeEmpty())
                return true;
        }
        return false;
    }

    public void accept(LexVisitor visitor) {
        visitor.visitChoiceLex(this);
    }
    
    public Lex getChildLex(int index) {
        return lexes[index];
    }
    
    public int getLexCount() {
        return lexes.length;
    }
}

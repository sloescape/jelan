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
 * A Lex rule that matches all of the Lexes in a Lex list in turn.
 * It also accepts a minimum match count that specified the number of child elements
 * that must match if matching is not to fail.  By default all child elements
 * must match.
 */ 

public class SeqLex extends AbstractLex {

    private Lex[] lexes;
    private int requiredCount;

    public SeqLex(int requiredCount, Lex... lexes) {
        if (lexes == null || lexes.length < 1)
            throw new RuntimeException("At least one lex required");
        this.lexes = lexes;
        this.requiredCount = requiredCount;
    }

    public SeqLex(Lex... lexes) {
        if (lexes == null || lexes.length < 1)
            throw new RuntimeException("At least one lex required");
        this.lexes = lexes;
        this.requiredCount = lexes.length;
    }

    public Match matches(Lexer lexer) {
        boolean matchSeen = false;
        for (int i=0; i < lexes.length; i++) {
            Match match = lexes[i].matches(lexer);
            switch (match) {
                case MATCHED:
                    matchSeen = true;
                    break;
                case EMPTY:
                    break;
                case UNMATCHED:
                    if (!matchSeen)
                        return Match.EMPTY;
                    else 
                        return i >= requiredCount ? Match.UNMATCHED : Match.FAILED;
                case FAILED:
                    return Match.FAILED;
            }
        }
        return matchSeen ? Match.MATCHED : Match.EMPTY;
    }

    public boolean mayBeEmpty() {
        for (Lex lex : lexes) {
            if (!lex.mayBeEmpty())
                return false;
        }
        return true;
    }

    public void accept(LexVisitor visitor) {
        visitor.visitSeqLex(this);
    }
    
    public Lex getChildLex(int index) {
        return lexes[index];
    }
    
    public int getLexCount() {
        return lexes.length;
    }
}

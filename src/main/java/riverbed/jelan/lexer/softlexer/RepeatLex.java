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
 * A Lex rule that repeatedly matches a child Lex until it stops matching.   
 */
public class RepeatLex extends AbstractLex {

    private Lex lex;
    private int requiredCount;
    
    public RepeatLex(Lex lex) {
        this(lex,0);
    }

    public RepeatLex(Lex lex, int requiredCount) {
        this.lex = lex;
        this.requiredCount = requiredCount;
    }

    public Match matches(Lexer lexer) {
        int i = 0;
        Match match = lex.matches(lexer);
        while (match == Match.MATCHED) {
            i++;
            match = lex.matches(lexer);
        }
            
        if (match != Match.FAILED) {
            if (i == 0) 
                match = requiredCount == 0 ? Match.EMPTY : Match.UNMATCHED;
            else if (i >= requiredCount)
                match =  Match.MATCHED;
            else {
                match = Match.FAILED;
                lexer.error("Repeat failure");
            }
        }
        return match;
    }

    public boolean mayBeEmpty() {
        return requiredCount == 0;
    }

    public void accept(LexVisitor visitor) {
        visitor.visitRepeatLex(this);
    }
    
    public Lex getChildLex() {
        return lex;
    }
}

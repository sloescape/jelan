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
import riverbed.jelan.lexer.charset.CharSet;

/**
 * A Lex rule that matches a character that is not a member of a given character set.
 */
public class NotCharSetLex extends AbstractLex {

    private CharSet charSet;
    
    public NotCharSetLex(CharSet charSet) {
        this.charSet = charSet;
    }
    
    public Match matches(Lexer lexer) {
        CharSource cs = lexer.charSource();
        if (!cs.finished() && !charSet.contains(cs.getChar())) {
            cs.consume();
            return Match.MATCHED;
        }
        return Match.UNMATCHED;
    }

    public boolean mayBeEmpty() {
        throw new RuntimeException("NotCharSetLex mayBeEmpty not supported");
    }

    public void accept(LexVisitor visitor) {
        visitor.visitNotCharSetLex(this);
    }

}

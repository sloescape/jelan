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

import riverbed.jelan.lexer.Token;

/**
 * An interface that receives call-outs from a CallRule and SaveTokenRule.
 */
public interface ParseHandler {
    
    void startCall(Object marker);
    
    void endCall(Object marker, boolean b);
    
    /**
     * Tag the current token with a given name
     * @param key the key to be associated with the token
     * @param token the token associated with the name 
     */
    public void saveToken(Object key, Token token);
    
    default public void saveToken(Object key, Token token, int tokenStart) {
        saveToken(key, token);
    }
    

}

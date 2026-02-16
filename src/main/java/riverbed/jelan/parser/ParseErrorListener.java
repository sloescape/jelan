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
package riverbed.jelan.parser;

import java.text.MessageFormat;

import riverbed.jelan.lexer.Lexer;

/**
 * Interface through which parse errors are reported.
 */
public interface ParseErrorListener {

    /**
     * Report an error detected during parsing. 
     * 
     * @param text description  of the error
     * @param lexer provides context for the error
     */
    void error(String text, Lexer lexer);
    
    /**
     * Report a localisable error detected during parsing.   
     * 
     * @param messageCode a code for the error 
     * @param defaultMessage default message text for the error 
     * @param lexer provides context for the error
     * @param parameters additional parameters to the message.  Will be available to the message at 2 + parameter index. 
     * 
     */
    default void error(String messageCode, String defaultMessage, Lexer lexer, Object... parameters) {
        Object[] params = new Object[parameters.length + 2];
        System.arraycopy(parameters, 0, params, 2, parameters.length);
        params[0] = lexer.currentToken();
        params[1] = lexer.currentLocation();
        error(MessageFormat.format(defaultMessage, params ), lexer);
    }
    
}

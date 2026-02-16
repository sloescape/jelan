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
import riverbed.jelan.lexer.Token;

/**
 * Thrown to report an error in parsing.  This error may indicate problems
 * in parser set up or execution.
 */
public class ParseException extends RuntimeException {

    /** Version identifier for serialised representation */
    private static final long serialVersionUID = -4024071804203710558L;

    private String messageCode;

    private String defaultMessage;

    private Token currentToken;

    private int currentLocation;

    private Object[] parameters;

    public ParseException(String s, Lexer lexer) {
        super(s + ", scanning " + lexer.currentToken() + " at " +
                lexer.currentLocation());
    }

    public ParseException(String messageCode, String defaultMessage, Lexer lexer, Object... parameters) {
        super(MessageFormat.format(defaultMessage, buildParameters(lexer, parameters)));
        this.messageCode = messageCode;
        this.defaultMessage = defaultMessage;
        this.currentToken = lexer.currentToken();
        this.currentLocation = lexer.currentLocation();
        this.parameters = parameters;
    }

    private static Object[] buildParameters(Lexer lexer, Object[] params) {
        Object[] newParams = new Object[params.length + 2];
        System.arraycopy(params, 0, newParams, 2, params.length);
        newParams[0] = lexer.currentToken();
        newParams[1] = lexer.currentLocation();
        return newParams;
    }

    public String getMessageCode() {
        return messageCode;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }

    public Token getCurrentToken() {
        return currentToken;
    }

    public int getCurrentLocation() {
        return currentLocation;
    }

    public Object[] getParameters() {
        return parameters;
    }
}

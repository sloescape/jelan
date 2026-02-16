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

import java.text.MessageFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import riverbed.jelan.lexer.Lexer;
import riverbed.jelan.parser.ParseErrorListener;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.Rule.Match;

/**
 * A subclass of SoftParser that adds debug logging on selected method 
 * calls.
 */
public class DebugParser extends SoftParser {
    
    private static final Logger log = LoggerFactory.getLogger(DebugParser.class);

    int nestingCount;
    
    public DebugParser(ParseGrammar grammar, Lexer lexer, Object handler) {
        super(grammar, lexer, handler);
    }
    
    public DebugParser(ParseGrammar grammar, Lexer lexer, Object handler, ParseErrorListener errorListener) {
        super(grammar, lexer, handler, errorListener);
    }

    public void error(String messageCode, String defaultMessage, Object... parameters) {
        if (log.isDebugEnabled()) {
            Object[] params = new Object[parameters.length + 2];
            System.arraycopy(parameters, 0, params, 2, parameters.length);
            params[0] = currentToken();
            params[1] = currentLocation();
            log.debug("error: {}", MessageFormat.format(defaultMessage, parameters));
        }
        super.error(messageCode, defaultMessage, parameters);
    }

    public Match matchRule(Rule rule) {
        if (log.isDebugEnabled()) {
            log.debug(dupl(">",nestingCount) + " try " + rule + " on " + this.currentToken()); 
            nestingCount++;
            Match match = super.matchRule(rule);
            nestingCount--;
            log.debug(dupl("<",nestingCount) + " " + match + " " + rule); 
            return match;
        }
        else 
            return super.matchRule(rule);
    }

    private String dupl(String string, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i=0; i < count; i++)
            sb.append(string);
        return sb.toString();
    }

    public Match requireRule(Rule rule) {
        if (log.isDebugEnabled()) {
            nestingCount++;
            log.debug(dupl(">",nestingCount) + " require " + rule);
            Match match = super.requireRule(rule);
            log.debug(dupl("<",nestingCount) + " end require " + rule);
            nestingCount--;
            return match;
        }
        else 
            return super.requireRule(rule);
    }
}

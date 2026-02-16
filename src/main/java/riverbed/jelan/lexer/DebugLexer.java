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
package riverbed.jelan.lexer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import riverbed.jelan.lexer.softlexer.LexGrammar;
import riverbed.jelan.lexer.softlexer.SoftLexer;

/**
 * A subclass of SoftLexer that adds debug logging. A subclass has been used in
 * place of direct logging in SoftLexer to avoid any impact on the performance
 * of low level token based operations when debug is not required.
 */
public class DebugLexer extends SoftLexer {

    /** Destination for all log output */
    private static final Logger log = LoggerFactory.getLogger(DebugLexer.class);

    public DebugLexer(LexGrammar grammar, CharSource charSource) {
        super(grammar, charSource);
    }

    public DebugLexer(LexGrammar grammar, String text) {
        super(grammar, text);
    }

    public boolean matchesClass(Class<? extends Token> clazz) {
        Token current = currentToken();
        boolean matches = super.matchesClass(clazz);
        if (log.isDebugEnabled()) {
            log.debug(current + (matches ? " matches type " : " does not match type ")
                    + clazz.getSimpleName());
        }
        return matches;
    }

    public Token nextToken() {
        Token current = super.nextToken();
        if (log.isDebugEnabled()) {
            log.debug("Retrieved token " + current);
        }
        return current;
    }

    public boolean stepToken(Token token) {
        Token current = currentToken();
        if (token.matches(current)) {
            if (log.isDebugEnabled()) {
                log.debug(current + " matched");
            }
            nextToken();
            return true;
        }
        if (log.isDebugEnabled()) {
            log.debug(current + " does not match " + token);
        }
        return false;
    }

    public void error(String text) {
        if (log.isDebugEnabled()) {
            Throwable throwable = new RuntimeException("Debug lexer error: " + text);
            log.debug(text, throwable);
        }
        super.error(text);
    }
}

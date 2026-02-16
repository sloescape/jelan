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

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import riverbed.jelan.lexer.Token;

/**
 * An abstract handler that maintains the parse state an a stack of contexts, where
 * each context is a map of the current saved tokens.  The context stack is 
 * pushed and popped by mark rules present in the grammar. Subclasses as a minimum
 * must override the handle method. 
 */
public abstract class StackHandler implements ParseHandler {

    /** Destination for all log output */
    private static final Logger log = LoggerFactory.getLogger(StackHandler.class);

    private Map<Object,Token> currentContext = new HashMap<Object,Token>();

    private Stack<Map<Object, Token>> contextStack;

    public void startCall(Object marker) {
        if (contextStack == null)
            contextStack = new Stack<Map<Object,Token>>();
        if (currentContext.isEmpty())
            contextStack.push(null);
        else {
            contextStack.push(currentContext);
            currentContext = new HashMap<Object,Token>();
        }
    }
    
    public void endCall(Object marker, boolean matched) {
        if (matched)
            handle(marker, currentContext);
        if (contextStack == null || contextStack.isEmpty())
            throw new RuntimeException("No context to pop");
         Map<Object, Token> poppedContext = contextStack.pop();
         if (poppedContext == null)
             currentContext.clear();
         else
             currentContext = poppedContext;
    }

    /**
     * Add a token as a named value to the current context
     * @param name the name for the value
     * @param token the token mapped to the name 
     */
    public void saveToken(Object key, Token token) {
        Token t = currentContext.put(key, token);
        if (t != null)
            log.warn("Key " + key + ", value " + t + " overwritten by " + token);
    }
    
    protected abstract void handle(Object marker, Map<Object, Token> context);

    protected Map<Object, Token> getCurrentContext() {
        return currentContext;
    }
}

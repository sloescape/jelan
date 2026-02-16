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
 * An interface representing a lexical analysis rule.  A rule is expected to 
 * examine the Lexer character source and indicate whether the rule was matched.
 * As side effects, the rule may consume characters from the character source
 * and may indicate to the Lexer that a token has been found.    
 */
public interface Lex {

    /** An enumeration of the possible outcomes of Lex matching. */ 
    public enum Match {
        /** The rule matched the input characters */
        MATCHED,
        /** The rule did not match the input characters */
        UNMATCHED,
        /** The rule did not match any input characters but rule can be empty */
        EMPTY, 
        /** Matching rule initially matched but then failed to match */
        FAILED
        }

    /**
     * Try to match this rule with the current character source and return the 
     * match outcome.
     * @param lexer the lexer managing the analysis
     * @return a Match value indicating the outcome
     */
    public Match matches(Lexer lexer);

    /**
     * Accept a visitor to the lex.
     * 
     * @param visitor receives indication of each of the initial characters
     */
    public void accept(LexVisitor visitor);


    /**
     * A visitor to the rule requesting information on the valid initial characters
     * allowed.
     * @param visitor the visitor to receives lex information
     */
//    public void accept(CharacterVisitor visitor);
    /**
     * Return true if this rule can match empty input
     * @return true if this rule can match empty input otherwise false
     */
    public boolean mayBeEmpty();
    
}
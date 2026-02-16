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

/**
 * Interface representing a parser grammatical rule.  
 */
public interface Rule {

    /** enumeration of the possible outcomes of matching */
    public enum Match {
        /** The rule matched the input tokens */
        MATCHED,
        /** The rule did not match the input tokens */
        UNMATCHED,
        /** The rule did not match any input tokens but rule can be empty */
        EMPTY, 
        /** The rule partly matched but then failed to match */
        FAILED
        }
    
    /**
     * Try to match this rule with the current parser input and return the
     * match outcome.
     * @param parser the parser managing the analysis 
     * @return a Match value indicating the outcome
     */
    Match matches(Parser parser);

    /**
     * Require that this rule matches the current parser input.  If the rule
     * does not match, an error is signalled to the parser.  
     * @param parser the parser managing the analysis 
     * @return a Match value indicating the outcome
     */
    Match require(Parser parser);

    /**
     * Accept a visitor to the rule.
     * @param visitor the visitor to receives rule information
     */
    public void accept(RuleVisitor visitor);

}

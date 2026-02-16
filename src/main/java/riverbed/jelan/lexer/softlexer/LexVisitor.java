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

/**
 * Interface defining a lex visitor. 
 */
public interface LexVisitor {

    /**
     * @param charSetLex
     */
    void visitCharSetLex(CharSetLex charSetLex);

    /**
     * @param makeLex
     */
    void visitMakeLex(MakeLex makeLex);

    /**
     * @param mappedChoiceLex
     */
    void visitMappedChoiceLex(MappedChoiceLex mappedChoiceLex);

    /**
     * @param notCharSetLex
     */
    void visitNotCharSetLex(NotCharSetLex notCharSetLex);

    /**
     * @param optLex
     */
    void visitOptLex(OptLex optLex);

    /**
     * @param repeatLex
     */
    void visitRepeatLex(RepeatLex repeatLex);

    /**
     * @param seqLex
     */
    void visitSeqLex(SeqLex seqLex);

    /**
     * @param tokenLex
     */
    void visitTokenLex(TokenLex tokenLex);

    /**
     * @param choiceLex
     */
    void visitChoiceLex(ChoiceLex choiceLex);

    /**
     * @param unmatchedLex
     */
    void visitUnmatchedLex(UnmatchedLex unmatchedLex);

}

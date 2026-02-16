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

/**
 * Package implementing a lexer where the rules for identifying 
 * tokens are described by a graph of Lex instances.  
 * 
 * The Lex graph is soft in that it is constructed at run-time by client programs.
 * The API for Lex graph construction is designed to resemble Extended Backus-Naur
 * Form(EBNF), making it succinct and reasonably easy to write given a formal 
 * grammar specification. A Lex graph can be re-used for multiple lexical analyses
 * and, if used correctly, should be thread-safe.  
 *  
 * The soft lexer only supports LL(1) grammars and uses a recursive descent 
 * analysis approach.  Analysis is designed to be relatively fast avoiding 
 * creation of object instances where possible but does involve sequential 
 * comparisons.       
 *    
 * The primary motivation for developing this lexer is that I am not a fan
 * of code generation, commonly used in lexing/parsing frameworks,
 * and wanted to explore an alternative approach.
 * 
 * Current Issues:<ul>
 *   <li>Debugging lexer problems is hard.  Consider how to add better 
 *   diagnostics without reducing performance.</li>
 *   <li>Minimising the need for sequential comparisons requires further 
 *   investigation.</li> 
 * </ul>
 */
package riverbed.jelan.lexer.softlexer;


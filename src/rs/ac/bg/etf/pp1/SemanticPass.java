package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.HashMap;

import org.apache.log4j.Logger;

import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;
import rs.ac.bg.etf.pp1.ast.*;

public class SemanticPass extends VisitorAdaptor {
	
	public SemanticPass(){
		initMap();
	}
	
	private void initMap() {
		this.typeMap.put(0, "void");
		this.typeMap.put(1, "int");
		this.typeMap.put(2, "char");
		this.typeMap.put(3, "array");
		this.typeMap.put(4, "class");
		this.typeMap.put(5, "bool");
		this.typeMap.put(6, "enum");
		this.typeMap.put(7, "interface");
		this.typeMap.put(8, "bool");
	}
	
	private String getFullTypeName(int id) {
		return typeMap.get(id);
	}
	
	public static final int Set = 8;
	
	public static final Struct setType = new Struct(Set);
	public static final Struct boolType = new Struct(Struct.Bool);
	
	HashMap<Integer, String> typeMap = new HashMap<>();
	ArrayList<Struct> actualPars = new ArrayList<Struct>();
	
	
	boolean errorDetected = false;
	boolean returnFound = false;
	boolean newDetected = false;
	
	//saves last processed type, for easier fetching
	Struct lastType;
	int constValue = 0;
	
	boolean isArray = false;
	int nVars;
	
	Logger log = Logger.getLogger(getClass());
	
	
	
	public void report_error(String message, SyntaxNode info) {
		
		errorDetected = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.error(msg.toString());
		
	}

	public void report_info(String message, SyntaxNode info) {
		
		StringBuilder msg = new StringBuilder(message); 
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.info(msg.toString());
		
	}
	
	public boolean passed() {
		return !errorDetected;
	}
	
	//SEMANTIC PASS
	
	
	@Override
	public void visit(Program program) {
		
		nVars = Tab.currentScope.getnVars();
		Tab.chainLocalSymbols(program.getProgName().obj); 
		
		Obj main = Tab.find("main");
		if(main == Tab.noObj) {
			report_error("Main method is not declared!", program);
		}else {
			report_info("Main method is declared",program);
		}
		
		Tab.closeScope();
		
		
	}
	
	@Override
	public void visit(ProgName progName) {
		progName.obj = Tab.insert(Obj.Prog, progName.getProgName(), Tab.noType);
		Tab.openScope();
	}
	
	@Override
	public void visit(Type type) {
		
		Obj node;
		node = Tab.find(type.getTypeName());
		//check if specified type exists in symbol table
		if( node == Tab.noObj) {
			report_error("Specified type " + type.getTypeName() + " doesn't exist in symbol table!", type);
			type.struct = Tab.noType;
		}else {
			//if type is predefined, check if the object node actually represents a type
			if(node.getKind() != Obj.Type) {
				report_error(type.getTypeName() + " doesn't represent a type!",type);
				type.struct = Tab.noType;
			}else {
				type.struct = node.getType();
			}
		}
		
		lastType = type.struct;
		
	}
	
	//CONST DECLARATION
	
	@Override
	public void visit(NumberConst numberConst) {
		
		numberConst.struct = Tab.intType;
		constValue = numberConst.getN1();
		
	}
	
	@Override
	public void visit(CharConst charConst) {
		
		charConst.struct = Tab.charType;
		constValue = charConst.getC1();
	}
	
	@Override
	public void visit(BoolTrue bt) {
		
		bt.struct = boolType;
		constValue = 1;
		
	}
	
	@Override
	public void visit(BoolFalse bt) {
		
		bt.struct = boolType;
		constValue = 0;
		
	}
	
	public void visit(FirstConst firstConst) {
		
		
		//check if const is already declared
		if(Tab.find(firstConst.getConstName()) != Tab.noObj) {
			report_error("Constant " + firstConst.getConstName() + " is already declared!", firstConst);
		}else {
			
			//check if variable and value are compatibile
			if(firstConst.getConstValueList().struct.assignableTo(firstConst.getType().struct)) {
				
				Obj constant = Tab.insert(Obj.Con, firstConst.getConstName(), lastType);
				constant.setAdr(constValue);
				report_info("Constant " + firstConst.getConstName() + " successfully declared!",firstConst);
			}else {
				report_error("Type: " + getFullTypeName(firstConst.getConstValueList().struct.getKind()) + " is not assignable to type " + getFullTypeName(lastType.getKind()) + "!",firstConst);
			}
			
		}
		
		
	}
	
	public void visit(RemainingConsts constant) {
		
		//check if const is already declared
		if(Tab.find(constant.getConstName()) != Tab.noObj) {
			report_error("Constant " + constant.getConstName() + " is already declared!", constant);
		}else {
			//check if variable and value are compatibile
			if(constant.getConstValueList().struct.assignableTo(lastType)) {
				
				Obj constantNew = Tab.insert(Obj.Con, constant.getConstName(), lastType);
				constantNew.setAdr(constValue);
				report_info("Constant " + constant.getConstName() + " successfully declared!",constant);
				
				
			}else {
				report_error("Type: " + getFullTypeName(constant.getConstValueList().struct.getKind()) + " is not assignable to type " + getFullTypeName(lastType.getKind()) + "!",constant);
			}
			
		}
		
	}
	
	//VAR DECLARATION
	
	public void visit(FirstVar firstVar) {
		
		//check if variable is already declared
		if(Tab.find(firstVar.getVarName()) != Tab.noObj) {
			report_error("Variable " + firstVar.getVarName() + " is already declared!", firstVar);
		}else {
			
			if(isArray) {
				Struct arr = new Struct(Struct.Array,lastType);
				Tab.insert(Obj.Var, firstVar.getVarName(), arr);
				
				report_info("Declared array: " + firstVar.getVarName(), firstVar);
				
				isArray = false;
			}else {
				report_info("Declared variable: " + firstVar.getVarName(), firstVar);
				Tab.insert(Obj.Var, firstVar.getVarName(), lastType);
			}
			
			
		}
		
		
	}
	
	public void visit(RemainingVars remaining) {
		
		//check if variable is already declared
				if(Tab.find(remaining.getRemainingVar()) != Tab.noObj) {
					report_error("Variable " + remaining.getRemainingVar() + " is already declared!", remaining);
				}else {
					
					if(isArray) {
						Struct arr = new Struct(Struct.Array,lastType);
						Tab.insert(Obj.Var, remaining.getRemainingVar(), arr);
						
						report_info("Declared array: " + remaining.getRemainingVar(), remaining);
						
						isArray = false;
					}else {
						report_info("Declared variable: " + remaining.getRemainingVar(), remaining);
						Tab.insert(Obj.Var, remaining.getRemainingVar(), lastType);
					}
					
					
				}
		
	}
	
	
	public void visit(Brackets brackets) {
		isArray = true;
	}
	
	
	//METHODS
	
	public void visit(MethodSignature methodSignature) {
		
		Obj node = Tab.find(methodSignature.getMethName());
		if( node != Tab.noObj) {
			report_error("Method  " + methodSignature.getMethName() + " is already declared!",methodSignature);
		}else {
			Obj meth = Tab.insert(Obj.Meth, methodSignature.getMethName(), lastType);
			methodSignature.obj = meth;
			Tab.openScope();
		}
		
	}
	
	public void visit(MethodDecl methodDecl) {
		
		returnFound = false;
		
		Tab.chainLocalSymbols(methodDecl.getMethodSignature().obj);
		Tab.closeScope();
	}
	
	public void visit(VoidMethod voidMethod) {
		
		lastType = Tab.noType;
		
	}
	
	public void visit(StatementReturn ret) {
		
		returnFound = true;
		
	}
	
	//DESIGNATOR
	
	public void visit(DesignatorSingle designator) {
		
		
		Obj des = Tab.find(designator.getName());
		
		//check if variable exists
		if(des == Tab.noObj) {
			report_error("Variable: " + designator.getName() + " is not declared!", designator);
			designator.obj = Tab.noObj;
		}else {
			designator.obj = des;
		}
		
	}
	
	public void visit(DesignatorArray designator) {
		
		Obj des = Tab.find(designator.getName());
		
		//check if variable exists
		if(des == Tab.noObj) {
			report_error("Array: " + designator.getName() + " is not declared!", designator);
			designator.obj = Tab.noObj;
		}else {
			
			
			if(des.getType().getKind() != Struct.Array) {
				report_error("Variable: " + designator.getName() + " does't represent an array!", designator);
				designator.obj = Tab.noObj;
			}else {
				designator.obj = des;
			}
			
		}
		
	}
	
	public void visit(ExprDesignator designator) {
		
		Obj des = designator.getDesignatorArray().obj;
		
		if (des == Tab.noObj) {
			report_error("Array: " + des.getName() + " is not declared!", designator);
			designator.obj = Tab.noObj;
		}else {
			
			if( designator.getExpr().struct != Tab.intType) {
				report_error("Array: " + des.getName() + " must have int value as index!", designator);
				designator.obj = Tab.noObj;
			}else {
				designator.obj = new Obj(Obj.Elem,des.getName(),des.getType().getElemType());
			}
			
		}
		
	}
	
	public void visit(DesignatorStatementAssignop des) {
		
		des.struct = des.getExpr().struct;
		
	}
	
	//STATEMENTS
	
	public void visit(DesignatorStat designator) {
		
		Obj des = designator.getDesignator().obj;
		
		if(des == Tab.noObj) {
			report_error("Designator: " + des.getName() + " isn't declared!", designator);
			//designator.obj = Tab.noObj;
		}else {
			
			if(designator.getDesignatorStatementList() instanceof DesignatorStatementPlusPlus || designator.getDesignatorStatementList() instanceof DesignatorStatementMinusMinus ) {
				
				String trim;
				
				if (designator.getDesignatorStatementList() instanceof DesignatorStatementPlusPlus) {
					trim = "increment";
				}else {
					trim = "decrement";
				}
				
				switch(des.getKind()) {
				
					case Obj.Var:
						
						if( des.getType() != Tab.intType) {
							report_error("Variable: " + des.getName() + " must be type of an int!", designator);
						}
						
						report_info("Success", designator);
						
						return;
						
					case Obj.Elem:
						
						if( des.getType() != Tab.intType) {
							report_error("Array: " + des.getName() + " must be an array of integers!", designator);
						}
						
						report_info("Success", designator);
						
						return;
						
					default:
						report_error("Only variables and array elements are valid for " + trim + "!", designator);
						return;
					
			
				}
				
			}
			
			else if( designator.getDesignatorStatementList() instanceof DesignatorStatementAssignop ) {
				
				
				
				switch(des.getKind()) {
				
					case Obj.Var:
						
						//check if variable is an array, because an array can only be initialized dynamically with new
						if( des.getType().getKind() == Struct.Array ) {
							
							//array
							
							if(designator.getDesignatorStatementList().struct == Tab.noType) {
								report_error("Value which is assigned to an array " + des.getName() +  " is not valid!",designator);
							}else {
								 if (!newDetected) {
							            report_error("Array initialization is possible only using operatior new!", designator);
							        }else {
							        	
							        	if(!des.getType().getElemType().compatibleWith(designator.getDesignatorStatementList().struct)) {
							        		
							        		report_error("Error initializing array! Types " + getFullTypeName(des.getType().getElemType().getKind()) + 
							        				" and " + getFullTypeName(designator.getDesignatorStatementList().struct.getKind()) + " aren't compatibile", designator);
							        		
							        	}
							        	
							        }
							}
							
							newDetected = false;
							
						}else {
							//not an array
							
							if(designator.getDesignatorStatementList().struct == Tab.noType) {
								report_error("Value which is assigned to an variable " + des.getName() +  " is not valid!",designator);
							}else {
								
								if (newDetected && des.getType() != setType) {
							        report_error("Variable doesn't represent an array!", designator);
							     }
							    
							    else if (!des.getType().compatibleWith(designator.getDesignatorStatementList().struct)) {
									report_error("Types " + getFullTypeName(des.getType().getKind()) + " and " + getFullTypeName(designator.getDesignatorStatementList().struct.getKind()) + " are"
											+ " not compatibile for value assignment!",designator);
								}
								
							}
							
							newDetected = false;
							
						}
						
						return;
					
					
					case Obj.Elem:
						
						if(designator.getDesignatorStatementList().struct == Tab.noType) {
							report_error("Value which is assigned to an array element " + des.getName() +  " is not valid!",designator);
						}else {
							
							if(newDetected) {
								report_error("Array element can't be dynamically initialized",designator);
								
							}
							
							else if(!des.getType().compatibleWith(designator.getDesignatorStatementList().struct)) {
								report_error("Types " + getFullTypeName(des.getType().getKind()) + " and " + getFullTypeName(designator.getDesignatorStatementList().struct.getKind()) + " are"
										+ " not compatibile for value assignment!",designator);
							}
							
						}
						
						newDetected = false;
						
						return;
					
					
					default:
						report_error("Designator: " + des.getName()
						+ " doesn't represent an array, array element or a variable!", designator);
						newDetected = false;
						return;	
				
				}	
				
			}
			
			else if (designator.getDesignatorStatementList() instanceof DesignatorStatementActPars) {
				
				//function call
				
				if(des.getKind() != Obj.Meth) {
					report_error("Designator: " + des.getName() + " doesn't represent a method", designator);
				}else {
					
					//predeclared methods
					if(des.getName().equals("chr")) {
						if(actualPars.size() != 1) {
							report_error("The number of actual arguments of the method " + des.getName() + " must be 1!", designator );
						}else {
							if(actualPars.get(0) != Tab.intType) {
								report_error("The type of the argument at position 0 of the method " + des.getName() + " must be int!", designator );
							}
						}
					}
					else if(des.getName().equals("ord")) {
						if(actualPars.size() != 1) {
							report_error("The number of actual arguments of the method " + des.getName() + " must be 1!", designator );
						}else {
							if(actualPars.get(0) != Tab.charType) {
								report_error("The type of the argument at position 0 of the method " + des.getName() + "must be char!", designator );
							}
						}
					}
					else if(des.getName().equals("len")) {
						if(actualPars.size() != 1) {
							report_error("The number of actual arguments of the method " + des.getName() + " must be 1!", designator );
						}else {
							if(actualPars.get(0).getKind() != Struct.Array) {
								report_error("The argument of method " + des.getName() + " must be an array of any type!", designator );
							}
						}
					}
					else if(des.getName().equals("add")) {
						if(actualPars.size() != 2) {
							report_error("The number of actual arguments of the method " + des.getName() + " must be 2!",designator );
						}else {
							if(actualPars.get(1) != setType) {
								report_error("First argument of the method " + des.getName() + " must be a set!",designator );
							}
							else if(actualPars.get(0) != Tab.intType) {
								report_error("Second argument of the method " + des.getName() + " must be an int", designator );
								//report_error(actualPars.get(1).getKind() + " " + actualPars.get(0).getKind() + " " + actualPars.get(0).getElemType(),null);
							}
						}
					}
					else if(des.getName().equals("addAll")) {
						if(actualPars.size() != 2) {
							report_error("The number of actual arguments of the method " + des.getName() + " must be 2!",designator );
						}else {
							if(actualPars.get(1) != setType) {
								report_error("First argument of the method " + des.getName() + " must be a set!",designator );
							}
							else if(actualPars.get(0).getKind() != Struct.Array || actualPars.get(0).getElemType() != Tab.intType ) {
								report_error("Second argument of the method " + des.getName() + " must be an array of integers!", designator );
								//report_error(actualPars.get(1).getKind() + " " + actualPars.get(0).getKind() + " " + actualPars.get(0).getElemType(),null);
							}
						}
					}
					
					
					
				}
				
				actualPars.clear();
			}
			
			
			
		}
		
	}
	
	public void visit(DesignatorStatementUnion designator) {
		
		Obj des1 = designator.getDesignator().obj;
		Obj des2 = designator.getDesignator1().obj;
		Obj des3 = designator.getDesignator2().obj;
		
		if(des1.getType() != setType || des2.getType() != setType || des3.getType() != setType) {
			report_error("All operands must be of set type", designator);
		}
	}
	
	public void visit(StatementRead statement) {
		
		Obj des = statement.getDesignator().obj;
		
		if(des.getKind() != Obj.Var && des.getKind() != Obj.Elem) {
			report_error("Read is only executable on variables and array elements!",statement);
		}else {
			
			//check if read parameter is type of int, char or bool
			if(des.getKind() == Obj.Var) {
				//variable
				if(des.getType() != Tab.intType && des.getType() != boolType && des.getType() != Tab.charType) {
					report_error("Parameter of the read func must be type of int, char or bool!!",statement);
				}
			}else {
				//array element
				if(des.getType() != Tab.intType && des.getType() != boolType && des.getType() != Tab.charType) {
					report_error("Parameter of the read func must be type of int, char or bool!!",statement);
				}
			}
			
		}
		
	}
	
	public void visit(StatementPrint stat) {
		
		if(stat.getExpr().struct != Tab.intType && stat.getExpr().struct != Tab.charType && stat.getExpr().struct != boolType && stat.getExpr().struct != setType ) {
			
			report_error("Invalid argument for the print function! The type must be int, char, bool, or set! ", stat);
			
		}
		
	}
	
	
	//FACTOR
	
	public void visit(FactorNumber factor) {
		factor.struct = Tab.intType;
	}
	
	public void visit(FactorChar factor) {
		factor.struct = Tab.charType;
	}
	
	public void visit(FactorFalse factor) {
		factor.struct = boolType;
	}
	
	public void visit(FactorTrue factor) {
		factor.struct = boolType;
	}
	
	public void visit(FactorDesignator factor) {
	    
		Obj test = factor.getDesignator().obj;
		
	    if(test != Tab.noObj) {
	    	
	    	factor.struct = test.getType();
	    	
	    }else {
	    	factor.struct = Tab.noType;
	    }
	    
		
	    
	}
	
	public void visit(FactorDesignatorFunc factor) {
		
		Obj des = factor.getDesignator().obj;
		
		factor.struct = des.getType();
		
		if(des == Tab.noObj) {
			report_error("Error! Method " + des.getName() + " isn't declared!",factor);
		}else {
			
			//predeclared methods
			if(des.getName().equals("chr")) {
				if(actualPars.size() != 1) {
					report_error("The number of actual arguments of the method " + des.getName() + " must be 1!", factor );
				}else {
					if(actualPars.get(0) != Tab.intType) {
						report_error("The type of the argument at position 0 of the method " + des.getName() + " must be int!", factor );
					}
				}
			}
			else if(des.getName().equals("ord")) {
				if(actualPars.size() != 1) {
					report_error("The number of actual arguments of the method " + des.getName() + " must be 1!", factor );
				}else {
					if(actualPars.get(0) != Tab.charType) {
						report_error("The type of the argument at position 0 of the method " + des.getName() + "must be char!", factor );
					}
				}
			}
			else if(des.getName().equals("len")) {
				if(actualPars.size() != 1) {
					report_error("The number of actual arguments of the method " + des.getName() + " must be 1!", factor );
				}else {
					if(actualPars.get(0).getKind() != Struct.Array) {
						report_error("The argument of method " + des.getName() + " must be an array of any type!", factor );
					}
				}
			}
			else if(des.getName().equals("add")) {
				if(actualPars.size() != 2) {
					report_error("The number of actual arguments of the method " + des.getName() + " must be 2!",factor );
				}else {
					if(actualPars.get(1) != setType) {
						report_error("First argument of the method " + des.getName() + " must be a set!",factor );
					}
					else if(actualPars.get(0) != Tab.intType) {
						report_error("Second argument of the method " + des.getName() + " must be an int", factor );
						//report_error(actualPars.get(1).getKind() + " " + actualPars.get(0).getKind() + " " + actualPars.get(0).getElemType(),null);
					}
				}
			}
			else if(des.getName().equals("addAll")) {
				if(actualPars.size() != 2) {
					report_error("The number of actual arguments of the method " + des.getName() + " must be 2!",factor );
				}else {
					if(actualPars.get(1) != setType) {
						report_error("First argument of the method " + des.getName() + " must be a set!",factor );
					}
					else if(actualPars.get(0).getKind() != Struct.Array || actualPars.get(0).getElemType() != Tab.intType ) {
						report_error("Second argument of the method " + des.getName() + " must be an array of integers!", factor );
						//report_error(actualPars.get(1).getKind() + " " + actualPars.get(0).getKind() + " " + actualPars.get(0).getElemType(),null);
					}
				}
			}
			
			
			
		}
		actualPars.clear();
		
	}
	
	public void visit(FactorExpr factor) {
		
		factor.struct = factor.getExpr().struct;
		
		
	}
	
	public void visit(FactorNew factor) {
		
		factor.struct = factor.getType().struct;
		
		newDetected = true;
		
	}
	
	public void visit(FactorNewExpr factor) {
		
		if(factor.getExpr().struct != Tab.intType) {
			
			report_error("Size must be int type!",factor);
			
		}
		
	}
	
	//TERM
	
	public void visit(TermFactor term) {
		term.struct = term.getFactor().struct;
	}
	
	public void visit(TermList term) {
		
		term.struct = Tab.intType;
		
		if(term.getTerm().struct.getKind() == Struct.Array || term.getFactor().struct.getKind() == Struct.Array) {
			report_error("An array can't be multiplied",term);
			term.struct = Tab.noType;
		}else {
			
			if(term.getTerm().struct != Tab.intType || term.getFactor().struct != Tab.intType) {
				report_error("Only integers are allowed as multipliers",term);
				term.struct = Tab.noType;
			}
			
		}
		
	}
	
	
	//EXPRESS
	
	public void visit(TermExpr expr) {
		
		expr.struct = expr.getTerm().struct;
		
	}
	
	
	public void visit(AddExpr expr) {
		
		expr.struct = Tab.intType;
		
		if(expr.getExpress().struct.getKind() == Struct.Array || expr.getTerm().struct.getKind() == Struct.Array) {
			report_error("Cannot perform addition on an array.",expr);
			expr.struct = Tab.noType;
		}else {
			
			if(expr.getExpress().struct != Tab.intType || expr.getTerm().struct != Tab.intType ) {
				report_error("Only integers are allowed as addends",expr);
				expr.struct = Tab.noType;
			}
			
		}
		
	}
	
	
	
	public void visit(ExprWithDash expr) {
		expr.struct = expr.getExpress().struct;
	}
	
	public void visit(ExprWithoutDash expr) {
		expr.struct = expr.getExpress().struct;
	}
	
	
	//FUNCTION PARAMS
	
	
	public void visit(ActPars actPars) {
		
		actualPars.add(actPars.getExpr().struct);
		
	}
	
	public void visit(AnotherExpr actPars) {
		actualPars.add(actPars.getExpr().struct);
	}
	
	public void visit(AnotherNumConst another) {
		another.obj = new Obj(Obj.Con,"$",Tab.intType);
		another.obj.setAdr(another.getNum());
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}

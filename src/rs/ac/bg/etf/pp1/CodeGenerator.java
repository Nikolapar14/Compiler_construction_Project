package rs.ac.bg.etf.pp1;


import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;

public class CodeGenerator extends VisitorAdaptor {

	private int mainPc;
	
	public int getMainPc() {
		return mainPc;
	}
	
	public void visit(MethodSignature method) {
		
		Code.put(Code.enter);
		Code.put(method.obj.getLevel());//b1
		Code.put(method.obj.getLocalSymbols().size());//b2
		
	}
	
	public void visit(MethodDecl methodDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	//FACTOR
	
	public void visit(FactorNumber factor) {
		
		Code.loadConst(factor.getNum());
		
	}
	
	public void visit(FactorChar factor) {
		Code.loadConst(factor.getC1());
	}
	
	public void visit(FactorTrue factor) {
		Code.loadConst(1);
	}
	
	public void visit(FactorFalse factor) {
		Code.loadConst(0);
	}
	
	public void visit(FactorDesignator factor) {
		Code.load(factor.getDesignator().obj);
	}
	
	public void visit(AddExpr addExpr) {
		
		if(addExpr.getAddop() instanceof AddopPlus) {
			Code.put(Code.add);
		}
		else if(addExpr.getAddop() instanceof AddopMinus) {
			Code.put(Code.sub);
		}
		
	}
	
	public void visit(TermList term) {
		
		if(term.getMulop() instanceof MulopMul) {
			Code.put(Code.mul);
		}
		else if(term.getMulop() instanceof MulopDiv) {
			Code.put(Code.div);
		}
		else {
			Code.put(Code.rem);
		}
		
	}
	
	public void visit(StatementPrint stat) {
		
		Obj numConst = stat.getAnotherNumConstList().obj;
		
		if(stat.getAnotherNumConstList() instanceof AnotherNumConst) {
			
			Code.loadConst(numConst.getAdr());
			
		}else {
			Code.loadConst(0);
		}
		
		
		if(stat.getExpr().struct == Tab.charType) {
			Code.put(Code.bprint);
		}else {
			Code.put(Code.print);
		}
		
		
	}
	
	public void visit(DesignatorArray des) {
		
		Code.load(des.obj);
		
	}
	
	public void visit(DesignatorStat designator) {
		
		if(designator.getDesignatorStatementList() instanceof DesignatorStatementAssignop) {
			Code.store(designator.getDesignator().obj);
		}
		else if(designator.getDesignatorStatementList() instanceof DesignatorStatementPlusPlus) {
			Code.load(designator.getDesignator().obj);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.store(designator.getDesignator().obj);
		}else {
			Code.load(designator.getDesignator().obj);
			Code.loadConst(1);
			Code.put(Code.sub);
			Code.store(designator.getDesignator().obj);
		}
		
	}
	
	public void visit(FactorNew factor) {
		
		Code.put(Code.newarray);
		
		if(factor.struct == Tab.charType) {
			Code.loadConst(0);
		}
		else {
			Code.loadConst(1);
		}
		
	}
	
	
	
	
	
	
	
}

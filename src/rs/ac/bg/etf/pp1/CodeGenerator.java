package rs.ac.bg.etf.pp1;


import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor {

	private int mainPc;
	
	private int addPc;
	private int addAllPc;
	
	public int getMainPc() {
		return mainPc;
	}
	
	public void add() {
		
		int skipCheck = 0;
			
		Obj add = Tab.find("add");
		add.setAdr(Code.pc);
		
		addPc = Code.pc;
		
		Code.put(Code.enter);
		Code.put(2);
		Code.put(2);
		
		//Ucitaj 1. element seta
		Code.put(Code.load_n + 0);
		Code.loadConst(0);
		Code.put(Code.aload);
		
		 //Ucitaj velicinu seta - 1; (0ti element je broj elemenata seta)
		Code.put(Code.load_n + 0);
		Code.put(Code.arraylength);
		Code.loadConst(1);
		Code.put(Code.sub);
		
		//Preskoci dodavanje ukoliko je size==len
		int pc = Code.pc + 1;
		Code.putFalseJump(Code.lt, 0);
		//THEN
		
		Code.loadConst(1);
		
		
		//U while petlji proveri da li se element vec nalazi u setu
		int whilePC = Code.pc;
		Code.put(Code.dup);
		Code.put(Code.load_n + 0);
		Code.loadConst(0);
		Code.put(Code.aload);
		
		int pcJmp = Code.pc + 1;
		Code.putFalseJump(Code.le, 0); // Element moze da se doda u set
		
		//WHILE
		Code.put(Code.load_n + 0);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x1);
		Code.put(Code.aload);
		Code.put(Code.load_1);
		
		int fault = Code.pc + 1;
		Code.putFalseJump(Code.ne, 0); // Element se vec nalazi u setu
		Code.loadConst(1);
		Code.put(Code.add);
		Code.putJump(whilePC);
		
		
		
		Code.fixup(pcJmp);
		//POP visak index sa steka
		Code.put(Code.pop);
		
		//Uvecaj broj elemenata seta za 1
		Code.put(Code.load_n + 0);
		Code.loadConst(0);
		Code.put(Code.dup2);
		Code.put(Code.aload);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.astore);
		
		//Dodaj element u set
		Code.put(Code.load_n + 0);
		Code.put(Code.load_n + 0);
		Code.loadConst(0);
		Code.put(Code.aload);
		Code.put(Code.load_1);
		Code.put(Code.astore);
		int skip = Code.pc + 1;
		Code.putJump(Code.pc + 2);
		
		//Code.putJump(whilePC);
		
		Code.fixup(fault);
		Code.put(Code.pop);
		
		Code.fixup(pc);
		
		Code.put(Code.exit);
		Code.put(Code.return_);
		
	}
	
	public void addAll() {
		
		Obj add = Tab.find("addAll");
		add.setAdr(Code.pc);
		
		
		Code.put(Code.enter);
		Code.put(2);
		Code.put(2);
		
		Code.loadConst(0);
		
		int whilePc = Code.pc;
		Code.put(Code.dup);
		Code.put(Code.load_1);
		Code.put(Code.arraylength);
		
		int falseJump = Code.pc + 1;
		Code.putFalseJump(Code.lt, 0);
		Code.put(Code.load_n + 0);
		Code.put(Code.load_1);
		
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.aload);
		
		int adr = addPc - Code.pc;
		
		Code.put(Code.call);
		Code.put2(adr);
		
		Code.loadConst(1);
		Code.put(Code.add);
		
		Code.putJump(whilePc);
		
		Code.fixup(falseJump);
		
		Code.put(Code.pop);
		
		Code.put(Code.exit);
		Code.put(Code.return_);
		
	}
	
	public void contains() {
		
		Obj add = Tab.find("contains");
		add.setAdr(Code.pc);
		
		Code.put(Code.enter);
		Code.put(2);
		Code.put(4); //s1 set, elem int, res bool(0/1), int i
		
		Code.loadConst(0);
		Code.put(Code.store_2);
		
		Code.loadConst(1);
		Code.put(Code.store_3);
		
		int loopAdr = Code.pc;
		Code.put(Code.load_3);
		Code.put(Code.load_n+0);
		Code.loadConst(0);
		
		Code.put(Code.aload);
		int endAdr = Code.pc + 1;
		Code.putFalseJump(Code.le, 0);
		
		Code.put(Code.load_n + 0);
		Code.put(Code.load_3);
		Code.put(Code.aload);
		Code.put(Code.load_1);
		
		int nextAdr = Code.pc + 1;
		Code.putFalseJump(Code.ne, 0);
		
		Code.put(Code.load_3);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.store_3);
		
		Code.putJump(loopAdr);
		
		Code.fixup(nextAdr);
		Code.loadConst(1);
		Code.put(Code.store_2);
		
		Code.fixup(endAdr);
		
		Code.put(Code.load_2);
		
		
		Code.put(Code.exit);
	    Code.put(Code.return_);
		
		
	}
	
	public void max() {
		
		Obj add = Tab.find("max");
		add.setAdr(Code.pc);
		
		Code.put(Code.enter);
		Code.put(1);
		Code.put(3); //s1 set, max int, int i
		
		Code.loadConst(1);
		Code.put(Code.store_2);
		
		
		
		
		Code.put(Code.load_n);
		Code.loadConst(1);
		Code.put(Code.aload);
		Code.put(Code.store_1);
		
		int loopPc = Code.pc;
		Code.put(Code.load_2);
		Code.put(Code.load_n);
		Code.loadConst(0);
		
		int retAdt = Code.pc + 1;
		Code.putFalseJump(Code.le, 0);
		
		Code.put(Code.load_n);
		Code.put(Code.load_2);
		Code.put(Code.aload);
		Code.put(Code.load_1);
		
		int setMax = Code.pc + 1;
		Code.putFalseJump(Code.gt, 0);
		
		Code.put(Code.load_n);
		Code.put(Code.load_2);
		Code.put(Code.aload);
		Code.put(Code.store_1);
		
		Code.fixup(setMax);
		
		Code.put(Code.load_2);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.store_2);
		
		Code.putJump(loopPc);
		
		Code.fixup(retAdt);
		Code.put(Code.pop);
		Code.put(Code.load_1);
		
		Code.put(Code.exit);
	    Code.put(Code.return_);
		
		
		
		
		
	}
	
	
	
	public void visit(ProgName prog) {
		
		add();
		addAll();
		contains();
		max();
		
	}
	
	public void visit(MethodSignature method) {
		
		method.obj.setAdr(Code.pc);
		if(method.getMethName().equalsIgnoreCase("main")) {
			this.mainPc = Code.pc;
		}
		Code.put(Code.enter);
		Code.put(method.obj.getLevel());
		Code.put(method.obj.getLocalSymbols().size());
		
	}
	
	public void visit(MethodDecl methodDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	//FACTOR
	
	public void visit(FactorNumber factor) {
		
		Code.loadConst(factor.getNum());
		
	}
	
	public void visit(FactorDesignatorFunc factor) {
		Obj des = factor.getDesignator().obj;
		
		if(des.getName() == "add" || des.getName() == "addAll" || des.getName() == "contains" || des.getName() == "max") {
			
			int adr = des.getAdr() - Code.pc;
			
			if(des.getName() == "max")System.out.println(des.getName());
			
			Code.put(Code.call);
			Code.put2(adr);
			
			//Code.loadConst(Code.pc +10);
			//Code.put(Code.dup_x2);
			//Code.put(Code.pop);
			//Code.putJump(des.getAdr());
			
			
			
		}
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
		
		int width;
		
		if(stat.getAnotherNumConstList() instanceof AnotherNumConst) {
			
			Code.loadConst(numConst.getAdr());
			width = numConst.getAdr();
			
		}else {
			Code.loadConst(0);
			width = 0;
		}
		
		
		if(stat.getExpr().struct == Tab.charType) {
			Code.put(Code.bprint);
		}else {
			
			if(stat.getExpr().struct == SemanticPass.setType) {
				
				if(stat.getExpr().struct == SemanticPass.setType) {
					
					Code.put(Code.pop);
					Code.put(Code.dup);
					
					Code.loadConst(1);
					Code.loadConst(1);
					
					int pcRet = Code.pc;
					Code.put(Code.dup_x2);
					Code.put(Code.pop);
					Code.put(Code.dup_x2);
					Code.put(Code.pop);
					
					Code.loadConst(0);
					Code.put(Code.aload);
					
					int fixUp = Code.pc + 1;
					Code.putFalseJump(Code.le, 0);
					
					Code.put(Code.dup2);
					Code.put(Code.aload);
					Code.loadConst(width);
					Code.put(Code.print);
					
					Code.loadConst(1);
					Code.put(Code.add);
					//Code.put(Code.dup);
					Code.put(Code.dup_x1);
					Code.put(Code.pop);
					Code.put(Code.dup);
					Code.put(Code.dup_x2);
					Code.put(Code.pop);
					Code.put(Code.dup_x2);
					Code.put(Code.pop);
					Code.put(Code.dup);
					
					Code.putJump(pcRet);
					
					Code.fixup(fixUp);
					Code.put(Code.pop);
					Code.put(Code.pop);
					
				}
				
			}
			else {
			
				Code.put(Code.print);
			}
			
			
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
			
			if(designator.getDesignator().obj.getKind() == Obj.Elem) {
				Code.put(Code.dup2);
			}
			
			Code.load(designator.getDesignator().obj);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.store(designator.getDesignator().obj);
		}else if(designator.getDesignatorStatementList() instanceof DesignatorStatementMinusMinus) {
			
			if(designator.getDesignator().obj.getKind() == Obj.Elem) {
				Code.put(Code.dup2);
			}
			
			Code.load(designator.getDesignator().obj);
			Code.loadConst(1);
			Code.put(Code.sub);
			Code.store(designator.getDesignator().obj);
		}else {
			
			Obj des = designator.getDesignator().obj;
			
			if(des.getName() == "add" || des.getName() == "addAll" || des.getName() == "contains" || des.getName() == "max") {
				
				int adr = des.getAdr() - Code.pc;
				
				if(des.getName() == "max")System.out.println(des.getName());
				
				Code.put(Code.call);
				Code.put2(adr);
				
				//Code.loadConst(Code.pc +10);
				//Code.put(Code.dup_x2);
				//Code.put(Code.pop);
				//Code.putJump(des.getAdr());
				
				
				
			}
			
			
		}
		
	}
	
	public void visit(DesignatorStatementUnion designator) {
		
		//s1 = s2 union s3
		
		//addAll za s1 i s2
		Code.loadConst(1);
		
		int whilePc = Code.pc;
		Code.put(Code.dup);
		Code.load(designator.getDesignator1().obj);
		Code.loadConst(0);
		Code.put(Code.aload);
		
		int falseJump = Code.pc + 1;
		Code.putFalseJump(Code.le, 0);
		Code.load(designator.getDesignator().obj);
		Code.load(designator.getDesignator1().obj);
		
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.aload);
		
		int adr = addPc - Code.pc;
		
		Code.put(Code.call);
		Code.put2(adr);
		
		Code.loadConst(1);
		Code.put(Code.add);
		
		Code.putJump(whilePc);
		
		Code.fixup(falseJump);
		
		Code.put(Code.pop);
		
		
		//addAll za s1 i s3
		Code.loadConst(1);
		
		int whilePc2 = Code.pc;
		Code.put(Code.dup);
		Code.load(designator.getDesignator2().obj);
		Code.loadConst(0);
		Code.put(Code.aload);
		
		int falseJump2 = Code.pc + 1;
		Code.putFalseJump(Code.le, 0);
		Code.load(designator.getDesignator().obj);
		Code.load(designator.getDesignator2().obj);
		
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.aload);
		
		int adr2 = addPc - Code.pc;
		
		Code.put(Code.call);
		Code.put2(adr2);
		
		Code.loadConst(1);
		Code.put(Code.add);
		
		Code.putJump(whilePc2);
		
		Code.fixup(falseJump2);
		
		Code.put(Code.pop);
		
		
	}
	
	public void visit(FactorNew factor) {
		
		if(factor.getType().struct == SemanticPass.setType) {
			Code.loadConst(1);
			Code.put(Code.add);
		}
		
		Code.put(Code.newarray);
		
		if(factor.struct == Tab.charType) {
			Code.loadConst(0);
		}
		else {
			Code.loadConst(1);
		}
		
	}
	
	public void visit(StatementReturn stat) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	public void visit(StatementRead read) {
		
		if(read.getDesignator().obj.getType() == Tab.charType) {
			Code.put(Code.bread);
		}else {
			Code.put(Code.read);
		}
		
		Code.store(read.getDesignator().obj);
		
	}
	
	
	
	
	
	
	
}

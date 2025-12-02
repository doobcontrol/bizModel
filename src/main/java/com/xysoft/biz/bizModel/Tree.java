package com.xysoft.biz.bizModel;

import com.xysoft.exception.XyException;

public abstract class Tree extends KBizModel {	
    protected Tree() throws XyException {
		super();
		// TODO Auto-generated constructor stub
	}

    static public String fUID = "fUID";  
    static public String fGrade = "fGrade"; 

    static public String fIsMinor = "fIsMinor";
    protected boolean minored = false;
    public boolean isMinored() {
		return minored;
	}
	protected void setMinored(boolean minored) {
		this.minored = minored;
	}

	private String topNodesID = "0";
	public String getTopNodesID() {
		return topNodesID;
	}
	protected void setTopNodesID(String topNodesID) {
		this.topNodesID = topNodesID;
	}
    
	protected void createFieldsAl() throws XyException
    {
		super.createFieldsAl();
		
        addAStringField("上级节点ID", fUID, 50);
        addAIntField("节点级别", fGrade);
        if (minored)
        {
            addAStringField("是否叶节点", fIsMinor, 1);
        }
    }   
}

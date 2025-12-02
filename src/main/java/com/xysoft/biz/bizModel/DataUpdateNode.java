package com.xysoft.biz.bizModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import com.xysoft.exception.XyException;

public abstract class DataUpdateNode {

    static public String dataV = "dataV";

    protected String newDbv;
	public String getNewDbv() {
		return newDbv;
	}

	protected String oldDbv;
    public String getOldDbv() {
		return oldDbv;
	}

	private DataUpdateNode preUn;
    public DataUpdateNode getPreUn() {
		return preUn;
	}
	public void setPreUn(DataUpdateNode preUn) {
		this.preUn = preUn;
	}

	private DataUpdateNode nextUn;
    public DataUpdateNode getNextUn() {
		return nextUn;
	}
	public void setNextUn(DataUpdateNode nextUn) {
		this.nextUn = nextUn;
	}

	private String updateError;
	public String getUpdateError() {
		return updateError;
	}
    
    public DataUpdateNode(DataUpdateNode inPreUn)
    {
        preUn = inPreUn;
    }
    public DataUpdateNode(DataUpdateNode inPreUn, DataUpdateNode inNextUn)
    {
        preUn = inPreUn;
        nextUn = inNextUn;
    }
    public DataUpdateNode()
    {

    }

    public void doUpdate(String CurrentDbv) throws XyException
    {
        if (CurrentDbv.equals(oldDbv))
        {
            nodeUpdate();
        }
        else
        {
        	DataUpdateNode currentVNode = searchCurrentVNode(CurrentDbv);
            if (currentVNode == null)
            {
    			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_DatabaseNotUpdateAble));
            }
            currentVNode.nodeUpdate();
        }     
    }

    private void nodeUpdate() throws XyException
    {
        //执行更新任务
        thisNodeUpdate();

        //写新版本号TargetDbv
        writeTargetV();

        //下一节点
        if (nextUn != null)
        {
            nextUn.nodeUpdate();
        }
    }

    private void writeTargetV() throws XyException
    {
    	LinkedHashMap<String,String> tHt = new LinkedHashMap<String,String>();
        tHt.put(BizPars.fBizParValue, newDbv);
        BizPars.getnSingInstance().updateByOneField(BizPars.fBizParName, dataV, tHt);
    }

    protected void thisNodeUpdate() throws XyException
    {
    }

    private DataUpdateNode searchCurrentVNode(String CurrentDbv)
    {
        if (CurrentDbv .equals(oldDbv) )
        {
            return this;
        }
        else if (preUn != null)
        {
            return preUn.searchCurrentVNode(CurrentDbv);
        }
        else
        {
            return null;
        }
    }

    public void setPars(LinkedHashMap<String,Object> cPars) throws XyException {    	
    }
    
    protected void addCommListTypeItem(
    		ArrayList<LinkedHashMap<String,String>> CommListTypeAl,
    		String infID,
    		String infName,
    		String infNote,
    		String infIndex,
    		String infIsTree
            )
    {
		LinkedHashMap<String,String> tempRecordHt = new LinkedHashMap<String,String>();
		CommListTypeAl.add(tempRecordHt);
        tempRecordHt.put(CommListType.fID, infID);
        tempRecordHt.put(CommListType.fName, infName);
        tempRecordHt.put(CommListType.fNote, infNote);
        tempRecordHt.put(CommListType.fIndex, infIndex);
        tempRecordHt.put(CommListType.fIsTree, infIsTree);
    } 
    protected void addCommListItem(
    		ArrayList<LinkedHashMap<String,String>> CommListAl,
    		String infUID,
    		String infID,
    		String infGrade,
    		String infTCode,
    		String infName,
    		String infNote,
    		String infIndex
        )
    {
    	LinkedHashMap<String,String> tempRecordHt = new LinkedHashMap<String,String>();
    	CommListAl.add(tempRecordHt);
        tempRecordHt.put(CommList.fUID, infUID);
        tempRecordHt.put(CommList.fID, infID);
        tempRecordHt.put(CommList.fGrade, infGrade);
        tempRecordHt.put(CommList.fTCode, infTCode);
        tempRecordHt.put(CommList.fName, infName);
        tempRecordHt.put(CommList.fNote, infNote);
        tempRecordHt.put(CommList.fIndex, infIndex);		
    }
}

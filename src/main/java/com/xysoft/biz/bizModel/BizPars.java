package com.xysoft.biz.bizModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import com.xysoft.exception.XyException;
import java.util.UUID;

public class BizPars extends KBizModel {

	public BizPars() throws XyException {
		tableCode=TableCode;		
	}
	static public BizPars getnSingInstance() throws XyException {
		return (BizPars)XyBizFactory.getDefaultBizObj(BizPars.class);
	}

    static public String TableCode = "tBizPars";   //table name    

    //Column names definition
    static public String fBizParName = "fBizParName";
    static public String fBizParValue = "fBizParValue";
        
    
	protected void createFieldsAl() throws XyException
    {
		super.createFieldsAl();
		
        addAStringField("parameter name", fBizParName, 50);
        addAStringField("parameter value", fBizParValue, 5000);
    }  
	
    public void addInitItem(
            String bizParName,
            String bizParValue
            )
    {
		LinkedHashMap<String,String> tempRecordHt = new LinkedHashMap<String,String>();
		initDataAl.add(tempRecordHt);

        tempRecordHt.put(fID, UUID.randomUUID().toString());
        tempRecordHt.put(fBizParName, bizParName);
        tempRecordHt.put(fBizParValue, bizParValue);
    }
    
    private LinkedHashMap<String, String> parsDic;
    public LinkedHashMap<String, String> getParsDic() throws XyException {
        if (parsDic == null)
        {
        	ArrayList<LinkedHashMap<String, String>> parTb = selectAll();
            parsDic = new LinkedHashMap<String, String>();
            for (LinkedHashMap<String, String> dr : parTb)
            {
                parsDic.put(dr.get(fBizParName).toString(), dr.get(fBizParValue).toString());
            }
        }

        return parsDic; 
	}
    
    public String getPar(String parName) throws XyException
    {
        if (!getParsDic().containsKey(parName))
        {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_InvalidParsName),parName);
        }

        return parsDic.get(parName);
    }

    public void changePar(String parName, String parValue) throws XyException
    {
        if (!getParsDic().containsKey(parName))
        {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_InvalidParsName),parName);
        }
        LinkedHashMap<String, String> tHt=new LinkedHashMap<String, String>();
        tHt.put(fBizParValue, parValue);
        updateByOneField(fBizParName, parName, tHt);
        parsDic.replace(parName, parValue);
    }
}

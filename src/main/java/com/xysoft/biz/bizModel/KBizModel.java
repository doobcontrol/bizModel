package com.xysoft.biz.bizModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.UUID;

import com.xysoft.exception.XyException;

public abstract class KBizModel extends XyBizModel {

	protected KBizModel() throws XyException {
		super();
		// TODO Auto-generated constructor stub
	}

	//引用本模型的模型列表
	public ArrayList<XyBizModel> ModelRefMeAl=new ArrayList<XyBizModel>();
	
	//主健代码
    static public String fID = "fID"; 
    
    //索引
    static public String fIndex = "fIndex";   //索引代码
    protected boolean indexed = false;
    public boolean isIndexed() {
		return indexed;
	}
	public void setIndexed(boolean indexed) {
		this.indexed = indexed;
	}

	//命名
    static public String fName = "fName";   
    protected boolean named = false;
	public boolean isNamed() {
		return named;
	}
	public void setNamed(boolean named) {
		this.named = named;
	}

    protected boolean subClassCreateKey=false;
    
	protected void createFieldsAl() throws XyException
    {
		super.createFieldsAl();
        if (!subClassCreateKey) //如果子类未生成主键，则在此处生成
        {
            addAMainPkField("ID", fID);
        }
        if (indexed)
        {
            addAIntField("序号", fIndex);
        }
        if (named)
        {
            addAStringField("名称", fName,100);
        }
    }        
	
	protected void addAMainPkField(
            String fFieldName,//
            String fFieldCode
    )
    {
		LinkedHashMap<String, String> fDataLhm = new LinkedHashMap<String, String>();
		fieldsLhm.put(fFieldCode, fDataLhm);

		fDataLhm.put(FieldName, fFieldName);
		fDataLhm.put(FieldCode, fFieldCode);
		fDataLhm.put(FieldDataType, FieldDataType_text);
		fDataLhm.put(FieldDataLength, "50");
		fDataLhm.put(FieldIsPrimaryKey, "1");
		fDataLhm.put(FieldIsForeignKey, "0");
    }
	
	public LinkedHashMap<String, String> selectByID(String sID) throws XyException{
		String sqlStr="select * from " + tableCode + " where " + fID + "='" + sID +"'";
		ArrayList<LinkedHashMap<String, String>> retList = QueryData(sqlStr);	
		
		LinkedHashMap<String, String> retMap = null;
		if(retList.size()==1) {
			retMap=retList.get(0);
		}
		return retMap;
	}    
	
	/**
	 * 根据引用本对象的一个对象的ID查询本对象记录,只有一条记录
	 * @param sID 引用对象的ID
	 * @param refObj 引用对象
	 * @param refField 引用本对象的字段名
	 * @return
	 * @throws XyException
	 */
	public LinkedHashMap<String, String> selectByRefObjID(String sID,KBizModel refObj,String refField) throws XyException{
		String refTableCode=refObj.getTableCode();
		String sqlStr="select "+tableCode+".* from " 
			+ tableCode+","+ refTableCode 
			+ " where "+ refTableCode + "." + fID + "='" + sID +"' "
			+ " and "+ refTableCode + "." + refField + "="+ tableCode + "." + fID
			;
		
		ArrayList<LinkedHashMap<String, String>> retList = QueryData(sqlStr);	
		
		LinkedHashMap<String, String> retMap = null;
		if(retList.size()==1) {
			retMap=retList.get(0);
		}
		return retMap;
	}    
	/**
	 * 查询条件为引了本表的一个外表一个字段的值
	 * @param ObjField  引用本表的字段
	 * @param sID 查询条件值，外表查询字段的值
	 * @param refObj  引用本表的对象（外表） ??现为KBizModel，应可以为XyBizModel
	 * @param refField 外表的查询字段
	 * @return
	 * @throws XyException
	 */
	public ArrayList<LinkedHashMap<String, String>> selectByRefObjField(String ObjField,String sID,KBizModel refObj,String refField) throws XyException{
		String refTableCode=refObj.getTableCode();
		String sqlStr="select "+tableCode+".* from " 
			+ tableCode+","+ refTableCode 
			+ " where "+ refTableCode + "." + ObjField + "='" + sID +"' "
			+ " and "+ refTableCode + "." + refField + "="+ tableCode + "." + fID
			;
		
		return QueryData(sqlStr);	
	}    


	
	public LinkedHashMap<String, String> fullSelectByID(String sID) throws XyException
    {
    	ArrayList<String> condictionList=new ArrayList<String>();
    	condictionList.add(tableCode + "." +fID + "='" + sID +"'");
    	
    	ArrayList<LinkedHashMap<String, String>> retList = fullSelect(condictionList);

		LinkedHashMap<String, String> retMap = null;
		if(retList.size()==1) {
			retMap=retList.get(0);
		}
		return retMap;
    }
	   
    public String insertKRecord(LinkedHashMap<String,String> recordHt) throws XyException
    {
    	String newKID=UUID.randomUUID().toString();
    	recordHt.put(fID, newKID);
    	insertRecord(recordHt);
    	return newKID;
    }

    public void updateByID(String sID,LinkedHashMap<String,String> recordHt) throws XyException {
    	updateByOneField(fID,sID,recordHt);
    }
    
    public void deleteByID(String sID) throws XyException {
    	deleteByOneField(fID,sID);
    }

}

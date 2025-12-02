package com.xysoft.biz.bizModel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.UUID;

import com.xysoft.db.xyDbService.DbService;
import com.xysoft.db.xyDbService.IDbAccess;
import com.xysoft.exception.XyException;

public abstract class XyBizModel {
	public static XyBizModel myDefault;
	
	protected XyBizModel() throws XyException {
	    createFieldsAl();
	}	
	
	private DbService myDbService;	
	public void setMyDbService(DbService myDbService) {
		this.myDbService = myDbService;
	}
	
	public ArrayList<LinkedHashMap<String, String>> QueryData(String queryString) throws XyException {
		ArrayList<LinkedHashMap<String, String>> retList=null;
		try {
			retList = myDbService.exeSqlForDataSet(queryString);
		}
		catch(SQLException el) {
			System.out.println("com.xysoft.biz.bizModel.XyBizModel:" + queryString);
			el.printStackTrace();
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLQueryFail),queryString);
		}
		return retList;
	}	
	public void UpdateData(String updateString) throws XyException {
		try {
			myDbService.exeSql(updateString);
		}
		catch(SQLException el) {
			System.out.println("com.xysoft.biz.bizModel.XyBizModel:" + updateString);
			el.printStackTrace();
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),updateString);
		}
	}
	
	static public String FieldCode=IDbAccess.FieldCode;
	static public String FieldDataType=IDbAccess.FieldDataType;
	static public String FieldDataType_text=IDbAccess.FieldDataType_text;
	static public String FieldDataType_int=IDbAccess.FieldDataType_int;
	static public String FieldDataType_float=IDbAccess.FieldDataType_float;
	static public String FieldDataType_date=IDbAccess.FieldDataType_date;
	static public String FieldDataLength=IDbAccess.FieldDataLength;
	static public String FieldIsPrimaryKey=IDbAccess.FieldIsPrimaryKey;
	static public String FieldIsForeignKey=IDbAccess.FieldIsForeignKey;
	static public String FieldForeignKeyTable=IDbAccess.FieldForeignKeyTable;
	static public String FieldForeignKeyField=IDbAccess.FieldForeignKeyField;
	
	static public String FieldCommListID="FieldCommListID";	
	static public String FieldName="FieldName";	
	
	LinkedHashMap<String, KBizModel> RefModelMap=new LinkedHashMap<String, KBizModel>();
	
	protected String tableCode;	
	public String getTableCode() {
		return tableCode;
	}

	LinkedHashMap<String, LinkedHashMap<String,String>> fieldsLhm;
	public LinkedHashMap<String, LinkedHashMap<String, String>> getFieldsLhm() {
		return fieldsLhm;
	}
	
	ArrayList<LinkedHashMap<String,String>> initDataAl;
	ArrayList<XyBizModel> initDataDepandAl;
    public ArrayList<LinkedHashMap<String, String>> getInitDataAl() {
		return initDataAl;
	}
    public void InitData() throws XyException{
    	try {
			myDbService.BeginTrans();
		} catch (SQLException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BeginTransFail),e);
		}
    	
    	for(LinkedHashMap<String, String> dataItem : initDataAl) {
    		insertRecord(dataItem);
    	}
    	
    	try {
			myDbService.CommitTrans();
		} catch (SQLException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_CommitTransFail),e);
		}
    }
    
    //
    static public String fNote = "fNote";   //
    protected boolean noted = false;
	public boolean isNoted() {
		return noted;
	}
	public void setNoted(boolean noted) {
		this.noted = noted;
	}

	protected void createFieldsAl() throws XyException
    {
    	fieldsLhm = new LinkedHashMap<String, LinkedHashMap<String,String>>();
        initDataAl = new ArrayList<LinkedHashMap<String,String>>();
        if (noted)
        {
            addAStringField("��ע", fNote, 200);
        }
    }
    protected void addAStringField(
            String fFieldName,//
            String fFieldCode,
            int fDataLength
    )
    {
		LinkedHashMap<String, String> fDataLhm = new LinkedHashMap<String, String>();
		fieldsLhm.put(fFieldCode, fDataLhm);

        fDataLhm.put(FieldName, fFieldName);
        fDataLhm.put(FieldCode, fFieldCode);
        fDataLhm.put(FieldDataType, FieldDataType_text);
        fDataLhm.put(FieldDataLength, String.valueOf(fDataLength));
        fDataLhm.put(FieldIsPrimaryKey, "0");
        fDataLhm.put(FieldIsForeignKey, "0");
    }
    protected void addAIntField(
            String fFieldName,//
            String fFieldCode
    )
    {
		LinkedHashMap<String, String> fDataLhm = new LinkedHashMap<String, String>();
		fieldsLhm.put(fFieldCode, fDataLhm);

        fDataLhm.put(FieldName, fFieldName);
        fDataLhm.put(FieldCode, fFieldCode);
        fDataLhm.put(FieldDataType, FieldDataType_int);
        fDataLhm.put(FieldIsPrimaryKey, "0");
        fDataLhm.put(FieldIsForeignKey, "0");
    }
    
    protected void addAKBoFKeyField(
            String fFieldName,//
            String fFieldCode,//
            String fForeignKeyTable,//
            KBizModel ForeignTableClass//	
    )
    {
		LinkedHashMap<String, String> fDataLhm = new LinkedHashMap<String, String>();
		fieldsLhm.put(fFieldCode, fDataLhm);

		fDataLhm.put(FieldName, fFieldName);
		fDataLhm.put(FieldCode, fFieldCode);
		fDataLhm.put(FieldDataType, FieldDataType_text);
		fDataLhm.put(FieldDataLength, "50");
		fDataLhm.put(FieldIsPrimaryKey, "0");
		fDataLhm.put(FieldIsForeignKey, "1");
		fDataLhm.put(FieldForeignKeyTable, fForeignKeyTable);
		fDataLhm.put(FieldForeignKeyField, KBizModel.fID);
		fDataLhm.put(FieldCommListID, "");
		//fDataLhm.put(FieldForeignTableClass, ForeignTableClass);
        
		if(!RefModelMap.containsKey(fForeignKeyTable)) {
			RefModelMap.put(fForeignKeyTable, ForeignTableClass);
		}
		
		ArrayList<XyBizModel> fkModelRefAl = ForeignTableClass.ModelRefMeAl;
        if (!fkModelRefAl.contains(this))
        {
            fkModelRefAl.add(this);
        }
    }
    protected void addAComFKeyField(
            String fFieldName,//
            String fFieldCode,//
            String fCommListID	
    ) throws XyException
    {
		LinkedHashMap<String, String> fDataLhm = new LinkedHashMap<String, String>();
		fieldsLhm.put(fFieldCode, fDataLhm);

		fDataLhm.put(FieldName, fFieldName);
		fDataLhm.put(FieldCode, fFieldCode);
		fDataLhm.put(FieldDataType, FieldDataType_text);
		fDataLhm.put(FieldDataLength, "50");
		fDataLhm.put(FieldIsPrimaryKey, "0");
		fDataLhm.put(FieldIsForeignKey, "1");
		fDataLhm.put(FieldForeignKeyTable, CommList.TableCode);
		fDataLhm.put(FieldForeignKeyField, KBizModel.fID);
		fDataLhm.put(FieldCommListID, fCommListID);
		//fDataLhm.put(FieldForeignTableClass, CommList.getnSingInstance()); //����map��ͨ��tablecode��ѯ


		if(!RefModelMap.containsKey(CommList.TableCode)) {
			RefModelMap.put(CommList.TableCode, CommList.getnSingInstance());
		}
		
		ArrayList<XyBizModel> fkModelRefAl = CommList.getnSingInstance().ModelRefMeAl;
        if (!fkModelRefAl.contains(this))
        {
            fkModelRefAl.add(this);
        }
    }
    
	public ArrayList<LinkedHashMap<String, String>> selectAll() throws XyException{
		String sqlStr="select * from " + tableCode;
		ArrayList<LinkedHashMap<String, String>> retList = QueryData(sqlStr);	
		
		return retList;
	}
	public ArrayList<LinkedHashMap<String, String>> selectByOneField(String fieldName, String fieldValue) throws XyException{
		String sqlStr="select * from " + tableCode + " where "+fieldName+"='"+fieldValue+"'";
		ArrayList<LinkedHashMap<String, String>> retList = QueryData(sqlStr);	
		
		return retList;
	}
	public ArrayList<LinkedHashMap<String, String>> selectByMutiField(LinkedHashMap<String, String> fvMap) throws XyException{
		String sqlStr="select * from " + tableCode + " where "+FieldValueMapToAndConditionString(fvMap);
		ArrayList<LinkedHashMap<String, String>> retList = QueryData(sqlStr);	
		
		return retList;
	}
	
	/**
	 * 根据本对象引用的一个KBizModel的一个字段值查询本对象
	 * @param fieldName0 引用KBizModel的字段
	 * @param up1Model 被引用的KBizModel
	 * @param field1Name 被引用的KBizModel上的查询字段
	 * @param field1Value 被引用的KBizModel上的查询字段值
	 * @return
	 * @throws XyException
	 */
	public ArrayList<LinkedHashMap<String, String>> selectOneUp(
			String fieldName0,KBizModel up1Model,String field1Name,String field1Value
			) throws XyException
	{		
		String sqlStr="select " + tableCode + ".* from " + tableCode + ","+up1Model.tableCode + 
				" where "
				+ tableCode + "."+fieldName0+"="+up1Model.tableCode + "."+KBizModel.fID
				+ " and " + up1Model.tableCode + "." + field1Name+"='"+field1Value+"'";
		
		ArrayList<LinkedHashMap<String, String>> retList = QueryData(sqlStr);
		return retList;	
		
	}	
	/**
	 * 同selectOneUp，但进行全查询
	 * @param fieldName0
	 * @param up1Model
	 * @param field1Name
	 * @param field1Value
	 * @return
	 * @throws XyException
	 */
	public ArrayList<LinkedHashMap<String, String>> fullselectOneUp(
			String fieldName0,KBizModel up1Model,String field1Name,String field1Value
			) throws XyException
	{		
		String fullselectStr=getfullSelectStr();
		
		String sqlStr="select " + tableCode + ".* from ("+fullselectStr+") as " + tableCode + ","+up1Model.tableCode + 
				" where "
				+ tableCode + "."+fieldName0+"="+up1Model.tableCode + "."+KBizModel.fID
				+ " and " + up1Model.tableCode + "." + field1Name+"='"+field1Value+"'";
		
		ArrayList<LinkedHashMap<String, String>> retList = QueryData(sqlStr);
		return retList;	
		
	}	
	public ArrayList<LinkedHashMap<String, String>> fullselectOneUp(
			String fieldName0,KBizModel up1Model,String field1Name,String field1Value,
			String otherCdn
			) throws XyException
	{		
		String fullselectStr=getfullSelectStr();
		
		String sqlStr="select " + tableCode + ".* from ("+fullselectStr+") as " + tableCode + ","+up1Model.tableCode + 
				" where "
				+ tableCode + "."+fieldName0+"="+up1Model.tableCode + "."+KBizModel.fID
				+ " and " + up1Model.tableCode + "." + field1Name+"='"+field1Value+"'" 
				+ " and " + otherCdn
				;
		
		ArrayList<LinkedHashMap<String, String>> retList = QueryData(sqlStr);
		return retList;	
		
	}
	
	public ArrayList<LinkedHashMap<String, String>> fullSelectByOneField(String fieldName, String fieldValue) throws XyException{

    	ArrayList<String> condictionList=new ArrayList<String>();
    	condictionList.add(tableCode + "." +fieldName + "='" + fieldValue +"'");
    	
    	ArrayList<LinkedHashMap<String, String>> retList = fullSelect(condictionList);
    	
    	return retList;
	}	
	public ArrayList<LinkedHashMap<String, String>> fullSelectByMutiField(LinkedHashMap<String, String> fvMap) throws XyException{

    	ArrayList<String> condictionList=new ArrayList<String>();
    	for(String field:fvMap.keySet()) {
    		condictionList.add(tableCode + "." +field + "='" + fvMap.get(field) +"'");
    	}    	
    	
    	ArrayList<LinkedHashMap<String, String>> retList = fullSelect(condictionList);
    	
    	return retList;
	}
	/// <summary>
    /// 执行全查询（含所有外键连接表记录，用leftjoin方式）
    /// </summary>
    /// <returns></returns>
    public ArrayList<LinkedHashMap<String, String>> fullSelect() throws XyException
    {
        return QueryData(getfullSelectStr());
    }
    /// <summary>
    /// 执行全查询（含所有外键连接表记录，用leftjoin方式）
    /// </summary>
    /// <returns></returns>
    public ArrayList<LinkedHashMap<String, String>> fullSelect(ArrayList<String> condictionList) throws XyException
    {
        return QueryData(getfullSelectStr(condictionList));
    }
    /// <summary>
    /// 执行全查询（含所有外键连接表记录，用leftjoin方式）
    /// </summary>
    /// <returns></returns>
    public ArrayList<LinkedHashMap<String, String>> fullSelect(ArrayList<String> condictionList, ArrayList<String> indexFieldList) throws XyException
    {
        return QueryData(getfullSelectStr(condictionList, indexFieldList));
    }
    /// <summary>
    /// 获取执行全查询（含所有外键连接表记录，用leftjoin方式）sql串
    /// </summary>
    /// <returns></returns>
    public String getfullSelectStr() throws XyException
    {
    	LinkedHashMap<String, ArrayList<String>> leftJoinDic = getAllLeftJoinData();
        
    	ArrayList<String> selectFieldList = getAllFieldsSelectList();
        selectFieldList.addAll(leftJoinDic.get("leftJoinFieldList"));

        ArrayList<String> selectTableList = leftJoinDic.get("leftJoinTableList");

        ArrayList<String> condictionList = null;

        ArrayList<String> indexFieldList = null;

        String sqlStr = SelectCreater(
            selectFieldList,
            selectTableList,
            condictionList,
            indexFieldList
            );

        return sqlStr;
    }
    /// <summary>
    /// 获取执行全查询（含所有外键连接表记录，用leftjoin方式）sql串
    /// </summary>
    /// <returns></returns>
    public String getfullSelectStr(ArrayList<String> condictionList) throws XyException
    {
    	LinkedHashMap<String, ArrayList<String>> leftJoinDic = getAllLeftJoinData();

    	ArrayList<String> selectFieldList = getAllFieldsSelectList();
        selectFieldList.addAll(leftJoinDic.get("leftJoinFieldList"));

        ArrayList<String> selectTableList = leftJoinDic.get("leftJoinTableList");
        
        ArrayList<String> indexFieldList = null;

        String sqlStr = SelectCreater(
            selectFieldList,
            selectTableList,
            condictionList,
            indexFieldList
            );

        return sqlStr;
    }
    /// <summary>
    /// 获取执行全查询（含所有外键连接表记录，用leftjoin方式）sql串
    /// </summary>
    /// <returns></returns>
    public String getfullSelectStr(ArrayList<String> condictionList, ArrayList<String> indexFieldList) throws XyException
    {
    	LinkedHashMap<String, ArrayList<String>> leftJoinDic = getAllLeftJoinData();

    	ArrayList<String> selectFieldList = getAllFieldsSelectList();
        selectFieldList.addAll(leftJoinDic.get("leftJoinFieldList"));

        ArrayList<String> selectTableList = leftJoinDic.get("leftJoinTableList");

        String sqlStr = SelectCreater(
            selectFieldList,
            selectTableList,
            condictionList,
            indexFieldList
            );

        return sqlStr;
    }
  /// <summary>
    /// 获取逗号分隔格式的字段字符串
    /// </summary>
    /// <returns></returns>
    public String getAllFieldsSelectCommaStr()
    {
    	String retStr = null;
        for(String fStr :  fieldsLhm.keySet())
        {
            if (retStr == null)
            {
                retStr = this.tableCode + "." + fStr;
            }
            else
            {
                retStr += "," + this.tableCode + "." + fStr;
            }
        }
        return retStr;
    }
    /// <summary>
    /// 获取字段List<string>格式，只含字段名
    /// </summary>
    /// <returns></returns>
    public ArrayList<String> getAllFieldsSelectList()
    {
    	ArrayList<String> retList = new ArrayList<String>();
        for (String fStr : fieldsLhm.keySet())
        {
            retList.add(this.tableCode + "." + fStr);
        }
        return retList;
    }

    /// <summary>
    /// 处理所有外键leftjoin连接，生成外表字段集及外表leftjoin串
    /// </summary>
    /// <returns></returns>
    public LinkedHashMap<String, ArrayList<String>> getAllLeftJoinData() throws XyException
    {
    	LinkedHashMap<String, ArrayList<String>> retD = new LinkedHashMap<String, ArrayList<String>>();
    	ArrayList<String> leftJoinFieldList = new ArrayList<String>();
    	ArrayList<String> leftJoinTableList = new ArrayList<String>();
        retD.put("leftJoinFieldList", leftJoinFieldList);
        retD.put("leftJoinTableList", leftJoinTableList);

        String tableString = this.tableCode;

        for (LinkedHashMap<String, String> fDataHp : fieldsLhm.values())
        {
            if (fDataHp.get(FieldIsForeignKey).equals("1"))
            {
                if (fDataHp.get(FieldForeignKeyTable).equals(CommList.TableCode))
                {
                    String leftJoinTable = CommList.TableCode;
                    String leftJoinTablePro = CommList.TableCode + fDataHp.get(FieldCode);
                    for (String fStr : CommList.getnSingInstance().getFieldsLhm().keySet())
                    {
                        leftJoinFieldList.add(leftJoinTablePro + "." + fStr + " " + fDataHp.get(FieldCode) + fStr);
                    }
                    tableString += " left join " + leftJoinTable + " " + leftJoinTablePro + " on " + tableCode + "."
                        + fDataHp.get(FieldCode) + "=" + leftJoinTablePro + "." + CommList.fID
                        ;
                }
                else
                {
                    String leftJoinTable = fDataHp.get(FieldForeignKeyTable);
                    String leftJoinTablePro = leftJoinTable + fDataHp.get(FieldCode);
                    KBizModel leftjoinObj = RefModelMap.get(fDataHp.get(FieldForeignKeyTable));
                    for (String fStr : leftjoinObj.getFieldsLhm().keySet())
                    {
                        leftJoinFieldList.add(leftJoinTablePro + "." + fStr + " " + fDataHp.get(FieldCode) + fStr);
                    }
                    tableString += " left join " + leftJoinTable + " " + leftJoinTablePro + " on " + tableCode + "."
                        + fDataHp.get(FieldCode) + "=" + leftJoinTablePro + "." + KBizModel.fID
                        ;
                }
            }
        }

        leftJoinTableList.add(tableString);
        return retD;
    }
    /// <summary>
    /// select语句生成器
    /// </summary>
    /// <param name="selectFieldList">选择字段集</param>
    /// <param name="selectTableList">选择表集</param>
    /// <param name="condictionList">选择条件集</param>
    /// <param name="indexFieldList">结果排序字段集</param>
    /// <returns></returns>
    public String SelectCreater(
    		ArrayList<String> selectFieldList,
    		ArrayList<String> selectTableList,
    		ArrayList<String> condictionList,
    		ArrayList<String> indexFieldList
        ) throws XyException
    {
        if (selectFieldList == null || selectFieldList.size() == 0)
        {
            //throw new Exception("无选择字段");
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_CreateNoSelectField));
        }
        if (selectTableList == null || selectTableList.size() == 0)
        {
            //throw new Exception("无选择表");
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_CreateNoSelectField));
        }
        String selectFieldString = ListStrToCommaString(selectFieldList);
        String selectTableString = ListStrToCommaString(selectTableList);
        String condictionString = ListStrToAndString(condictionList);
        String indexFieldString = ListStrToCommaString(indexFieldList);

        String sqlStr = "SELECT " + selectFieldString + " FROM " + selectTableString;
        if (condictionList != null)
        {
            sqlStr += " WHERE " + condictionString;
        }
        if (indexFieldString != null)
        {
            sqlStr += " ORDER BY " + indexFieldString;
        }

        return sqlStr;
    }    
    /// <summary>
    /// 把List<string>转换成以逗号分隔的string
    /// </summary>
    /// <returns></returns>
    public String ListStrToCommaString(ArrayList<String> stringList)
    {
    	String retStr = null;
        if (stringList != null)
        {
            for (String fStr : stringList)
            {
                if (retStr == null)
                {
                    retStr = fStr;
                }
                else
                {
                    retStr += "," + fStr;
                }
            }
        }

        return retStr;
    }
    /// <summary>
    /// 把List<string>转换成以and分隔的string
    /// </summary>
    /// <returns></returns>
    public String ListStrToAndString(ArrayList<String> stringList)
    {
    	String retStr = null;
        if (stringList != null)
        {
            for (String fStr : stringList)
            {
                if (retStr == null)
                {
                    retStr = fStr;
                }
                else
                {
                    retStr += " AND " + fStr;
                }
            }
        }

        return retStr;
    }
    
    public String FieldValueMapToAndConditionString(LinkedHashMap<String,String> fvMap) {
    	String retStr="";
    	
    	for(String key:fvMap.keySet()) {
    		if(!retStr.equals("")) {
    			retStr+=" and ";
    		}
    		retStr+=key + "='"+fvMap.get(key)+"'";
    	}
    	
    	return retStr;
    }

    //统计类
    public int selectCount() throws XyException {
    	String sqlStr = "";
        sqlStr = "select count(*) gcount from " + tableCode;
        
        ArrayList<LinkedHashMap<String, String>> retMap;
    	
        retMap = QueryData(sqlStr);			
        
        int retInt=Integer.parseInt(retMap.get(0).get("gcount"));
        return retInt;
    }
    public int selectCountByOneField(String fieldName, String fieldValue) throws XyException {
    	String sqlStr = "";
        sqlStr = "select count(*) gcount from " + tableCode + " where "+fieldName+"='"+fieldValue+"'";
        
        ArrayList<LinkedHashMap<String, String>> retMap;
    	
        retMap = QueryData(sqlStr);			
        
        int retInt=Integer.parseInt(retMap.get(0).get("gcount"));
        return retInt;
    }
    public int selectCountByMutiFields(LinkedHashMap<String,String> fvMap) throws XyException {
    	String sqlStr = "";
        sqlStr = "select count(*) gcount from " + tableCode + " where " + FieldValueMapToAndConditionString(fvMap);
        
        ArrayList<LinkedHashMap<String, String>> retMap;
    	
        retMap = QueryData(sqlStr);			
        
        int retInt=Integer.parseInt(retMap.get(0).get("gcount"));
        return retInt;
    }
    
    public ArrayList<LinkedHashMap<String, String>> selectGroupCount(String groupField) throws XyException{
    	String sqlStr = "";
        sqlStr = "select "+groupField+",count(*) gcount from " + tableCode + " group by " + groupField;
        
        ArrayList<LinkedHashMap<String, String>> retMap= QueryData(sqlStr);			
        
        return retMap;
    }    
    public ArrayList<LinkedHashMap<String, String>> selectGroupCount(String groupField,String otherCdn) throws XyException{
    	String sqlStr = "";
        sqlStr = "select "+groupField+",count(*) gcount from " + tableCode 
				+ " where " + otherCdn
        		+ " group by " + groupField;
        
        ArrayList<LinkedHashMap<String, String>> retMap= QueryData(sqlStr);			
        
        return retMap;
    }    
    public ArrayList<LinkedHashMap<String, String>> selectGroupCountOneUp(
    		String fieldName0,KBizModel up1Model,String group1Field
    		) throws XyException{
    	String sqlStr = "";
        sqlStr = "select "+ up1Model.tableCode + "." + group1Field+",count(*) gcount from " + tableCode + ","+up1Model.tableCode
				+ " where "
				+ tableCode + "."+fieldName0+"="+up1Model.tableCode + "."+KBizModel.fID
        		+ " group by "+up1Model.tableCode + "." + group1Field
				;
		
        ArrayList<LinkedHashMap<String, String>> retMap= QueryData(sqlStr);			
        
        return retMap;
    }
    public ArrayList<LinkedHashMap<String, String>> selectGroupCountOneUp(
    		String fieldName0,KBizModel up1Model,String group1Field,String otherCdn
    		) throws XyException{
    	String sqlStr = "";
        sqlStr = "select "+ up1Model.tableCode + "." + group1Field+",count(*) gcount from " + tableCode + ","+up1Model.tableCode
				+ " where "
				+ tableCode + "."+fieldName0+"="+up1Model.tableCode + "."+KBizModel.fID
				+ " and " + otherCdn
        		+ " group by "+up1Model.tableCode + "." + group1Field
				;
		
        ArrayList<LinkedHashMap<String, String>> retMap= QueryData(sqlStr);			
        
        return retMap;
    }
    
    public void insertRecord(LinkedHashMap<String,String> recordHt) throws XyException
    {
    	String sqlStr = "";
    	LinkedHashMap<String,String> iStrMap=makeInsertStr(recordHt);
        sqlStr = "insert into " + tableCode + "(" + iStrMap.get("fStr") + ") values(" + iStrMap.get("vStr") + ")";
        try {
			UpdateData(sqlStr);
		} catch (XyException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),sqlStr);
		}
    }
    public LinkedHashMap<String,String> makeInsertStr(LinkedHashMap<String,String> recordHt) {    	
    	String fieldsStr = "";
		String valuesStr = "";
		
		Set<String> keySet=recordHt.keySet();
	    for (String field : keySet)
	    {
	        if (fieldsStr != "")
	        {
	            fieldsStr += ",";
	            valuesStr += ",";
	        }
	        fieldsStr += field;
	        valuesStr += "'" + recordHt.get(field) + "'";
	    }
    	
    	LinkedHashMap<String,String> retMap=new LinkedHashMap<String,String>();
    	retMap.put("fStr", fieldsStr);
    	retMap.put("vStr", valuesStr);
    	return retMap;
    }

    public void updateByOneField(String fFieldCode, String fFieldValue,LinkedHashMap<String,String> recordHt) throws XyException
    {
    	String sqlStr 
    		= "update " + tableCode + " set " + makeUpdateStr(recordHt) + " where " + fFieldCode + "='" + fFieldValue + "'";
        
        try {
			UpdateData(sqlStr);
		} catch (XyException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),sqlStr);
		}
    }

    public void update(LinkedHashMap<String,String> recordHt) throws XyException {
    	String sqlStr = "update " + tableCode + " set " + makeUpdateStr(recordHt);
    
	    try {
			UpdateData(sqlStr);
		} catch (XyException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),sqlStr);
		}
    }
    public String makeUpdateStr(LinkedHashMap<String,String> recordHt) {
    	String retStr="";Set<String> keySet=recordHt.keySet();
        for (String field : keySet)
        {
            if (retStr != "")
            {
            	retStr  += ",";
            }
            retStr += field + "='" + recordHt.get(field) + "'";
        }
    	return retStr;
    }
    
    public void deleteByOneField(String fFieldCode, String fFieldValue) throws XyException
    {
    	String sqlStr = "";
        sqlStr = "delete from " + tableCode + " where " + fFieldCode + "='" + fFieldValue + "'";
        try {
			UpdateData(sqlStr);
		} catch (XyException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),sqlStr);
		}
    }
    public void deleteByMutiFields(LinkedHashMap<String,String> fvMap) throws XyException {
    	String sqlStr = "";
        sqlStr = "delete from " + tableCode + " where " + FieldValueMapToAndConditionString(fvMap);
        try {
			UpdateData(sqlStr);
		} catch (XyException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),sqlStr);
		}
    }

}

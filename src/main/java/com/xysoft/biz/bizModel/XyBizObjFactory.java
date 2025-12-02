package com.xysoft.biz.bizModel;

import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

import com.xysoft.db.xyDbService.DbService;
import com.xysoft.exception.XyException;

public class XyBizObjFactory {
	private DbService myDbService;	
	LinkedHashMap<Class, XyBizModel> bizObjMap;
	
	boolean createDb=false;
	public boolean isCreateDb() {
		return createDb;
	}

	String newDbConnectStr;
	public String getNewDbConnectStr() {
		return newDbConnectStr;
	}
	
	/**
	 * 
	 * @throws XyException 
	 */
	protected void InitXyBizObjFactory(
			boolean initdata,
			String initDataCreator,
			String testDataCreator,
			LinkedHashSet<String> bizObjInfoSet,
			LinkedHashMap<String, String> dbInfo
			) throws XyException
	{
		try {
			myDbService=new DbService(dbInfo);
		}
		catch(ClassNotFoundException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_DbAccessClassNotFound));
		}
		catch(IllegalAccessException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_DbAccessClassCannotAccess));
		}
		catch(InstantiationException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_DbAccessClassFailInstantiate));
		}
		catch(SQLException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_DbConnectFail));
		}
		catch (NoSuchMethodException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassFailInstantiate));
		} 
		catch (InvocationTargetException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassFailInstantiate));
		}
		finally 
		{
			
		}	

		try {
			//
			bizObjMap=new LinkedHashMap<Class, XyBizModel>();
			for(String objInfoType : bizObjInfoSet){
				Class<?> cls = Class.forName(objInfoType);
				if(!bizObjMap.containsKey(cls)) {					
					XyBizModel bizObj=(XyBizModel)cls.getDeclaredConstructor().newInstance();
					bizObj.setMyDbService(myDbService);
					bizObjMap.put(cls, bizObj);
					
					//初始数据
					if(initdata && !initDataCreator.equals("")) {
						cls = Class.forName(initDataCreator);
						IInitData InitDataObj=(IInitData)cls.getDeclaredConstructor().newInstance();
						InitDataObj.getInitData(bizObj);
					}
					
					//测试数据
					if(!testDataCreator.equals("")) {
						cls = Class.forName(testDataCreator);
						ITestData TestDataObj=(ITestData)cls.getDeclaredConstructor().newInstance();
						TestDataObj.getTestData(bizObj);
					}
				}
			}
		}
		catch(ClassNotFoundException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassNotFound));
		}
		catch(IllegalAccessException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassCannotAccess));
		}
		catch(InstantiationException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassFailInstantiate));
		}
		catch (NoSuchMethodException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassFailInstantiate));
		} catch (InvocationTargetException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassFailInstantiate));
		}
		finally 
		{
			
		}	
		String connectionString;
		if(!dbInfo.get("inited").equals("true") ) {
			createDb=true;
			newDbConnectStr = InitBizDatabase(dbInfo);
			connectionString=newDbConnectStr;
		}
		else {
			connectionString=dbInfo.get("connectionString");
			
		}
		try {
			myDbService.connect(connectionString);
		} catch (ClassNotFoundException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_DbAccessClassNotFound),e);
		} catch (SQLException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_DbConnectFail),e);
		}
	}

	public String InitBizDatabase(LinkedHashMap<String, String> dbInfo) throws XyException {
		
		String dbConnectString=null;
		try {
			myDbService.startCreateDb(dbInfo);
			
			//
			dbConnectString=myDbService.DbCreate(dbInfo);
			
			myDbService.endCreateDb();
			
			LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String,String>>> tableLhm = 
					new LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String,String>>>();
			for(XyBizModel xyBizModel: bizObjMap.values()) {
				tableLhm.put(xyBizModel.getTableCode(), xyBizModel.getFieldsLhm());
			}
			
			myDbService.createTable(tableLhm);	
			
			//
			ArrayList<XyBizModel> doneModel=new ArrayList<XyBizModel>(); 
			for(XyBizModel xyBizModel: bizObjMap.values()) {
				InitData(xyBizModel,doneModel);
			}
			
		}
		catch(ClassNotFoundException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_JDBCDriverNotFound));
		}
		catch(SQLException e) {
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_DbCreateTableFail), e);
		}
		finally 
		{
			
		}		
		
		return dbConnectString;
	}
	private void InitData(XyBizModel xyBizModel, ArrayList<XyBizModel> doneModel) throws XyException {
		if(!doneModel.contains(xyBizModel)) {
			if(xyBizModel.initDataDepandAl!=null) {
				for(XyBizModel dxyBizModel: xyBizModel.initDataDepandAl) {
					InitData(dxyBizModel,doneModel);
				}
			}
			xyBizModel.InitData();
			doneModel.add(xyBizModel);
		}		
	}

	public XyBizModel GetBizModel(Class cls) throws XyException {
		XyBizModel retBm;
		if(bizObjMap.containsKey(cls)) {
			retBm=bizObjMap.get(cls);
		}
		else {
			try {
				retBm=(XyBizModel)cls.getDeclaredConstructor().newInstance();
			} 
			catch(IllegalAccessException e) {
				throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassCannotAccess));
			}
			catch(InstantiationException e) {
				throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassFailInstantiate));
			}
			catch (NoSuchMethodException e) {
				throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassFailInstantiate));
			} catch (InvocationTargetException e) {
				throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_BizClassFailInstantiate));
			}
			
			retBm.setMyDbService(myDbService);
			bizObjMap.put(cls, retBm);
			
		}		
		return retBm;
	}
	
	//更新数据结构
    public void addTabls(ArrayList<XyBizModel> BaseModelList) throws XyException
    {
        try {
			myDbService.BeginTrans();
		} catch (SQLException e) {
			System.out.println("com.xysoft.biz.bizModel.XyBizObjFactory:addTabls");
			e.printStackTrace();
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),e);
		}       
            	
             
        //*，生成物理表
		LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String,String>>> tableLhm = 
				new LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String,String>>>();
		for(XyBizModel xyBizModel: BaseModelList) {
			tableLhm.put(xyBizModel.getTableCode(), xyBizModel.getFieldsLhm());
		}
		
		try {
			myDbService.createTable(tableLhm);
		} catch (SQLException e) {
			System.out.println("com.xysoft.biz.bizModel.XyBizObjFactory:addTabls");
			e.printStackTrace();
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),e);
		}	
		
		for(XyBizModel xyBizModel: BaseModelList) {
			xyBizModel.InitData();
		}

        try {
			myDbService.CommitTrans();
		} catch (SQLException e) {
			System.out.println("com.xysoft.biz.bizModel.XyBizObjFactory:addTabls");
			e.printStackTrace();
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),e);
		}
    }
    public void addFields(LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String,String>>> bmFieldDic) throws XyException
    {
        try {
			myDbService.BeginTrans();
		} catch (SQLException e) {
			System.out.println("com.xysoft.biz.bizModel.XyBizObjFactory:addFields");
			e.printStackTrace();
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),e);
		}
        for (String bm : bmFieldDic.keySet())
        {
            //生成本模型物理表    	
            String tempSql = "";

            for (String fieldsCode : bmFieldDic.get(bm).keySet())
            {
                tempSql = "";
                tempSql += " alter  table ";
                tempSql += bm;
                tempSql += " add  ";
                String fieldString = "";            //构建字段的sql串
                String foreignString = "";            //主键串
                if (fieldString != "")
                {
                    fieldString += ", ";
                }

                LinkedHashMap<String,String> fieldHt = bmFieldDic.get(bm).get(fieldsCode);
                fieldString += fieldHt.get(XyBizModel.FieldCode) + " ";
                String tDataType = fieldHt.get(XyBizModel.FieldDataType);

                if (tDataType == XyBizModel.FieldDataType_text)
                {
                    fieldString += " char varying(";
                    fieldString += fieldHt.get(XyBizModel.FieldDataLength) + " ";
                    fieldString += ")";
                }
                else if (tDataType == XyBizModel.FieldDataType_int)
                {
                    fieldString += " int ";
                }
                else if (tDataType == XyBizModel.FieldDataType_float)
                {
                    fieldString += " float ";
                }
                else if (tDataType == XyBizModel.FieldDataType_date)
                {
                    fieldString += " datetime ";
                }
                else
                {
                    fieldString += tDataType;
                }

                fieldString += " null ";

                //if (DataBaseType == "com.xiyuansoft.DataBasePro.SQLite.SQLiteDbAccess,com.xiyuansoft.DataBasePro.SQLite")
                //{
                    if (fieldHt.get(XyBizModel.FieldIsForeignKey) == "1")
                    {
                        //SQLite不支持ALTER TABLE加外键，需在此处支持，但需本方法递归避免生成表顺序不正确
                        //foreignString += ", ";
                        foreignString += "FOREIGN KEY ("
                            + fieldHt.get(XyBizModel.FieldCode) + ") REFERENCES "
                            + fieldHt.get(XyBizModel.FieldForeignKeyTable) + "("
                            + fieldHt.get(XyBizModel.FieldForeignKeyTable) + ")";
                    }
                    //}


                String exSql;
                exSql = tempSql + fieldString + "  ";
                ExeSql(exSql); 
                //exSql = tempSql + foreignString + "  ";
                //Ds.exeSql(exSql);
            }
        }
        try {
			myDbService.CommitTrans();
		} catch (SQLException e) {
			System.out.println("com.xysoft.biz.bizModel.XyBizObjFactory:addFields");
			e.printStackTrace();
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),e);
		}
    }
    public void ExeSql(String sqlStr) throws XyException
    {
    	try {
			myDbService.exeSql(sqlStr);
		} catch (SQLException e) {
			System.out.println("com.xysoft.biz.bizModel.XyBizObjFactory:ExeSql");
			e.printStackTrace();
			throw new XyException(new bizModelErrorCode(bizModelErrorCode.errorCode_SQLUpdateFail),e);
		}
    }
    
	public void update(String thisV, ArrayList<DataUpdateNode> duNodeList) throws XyException {
		if(duNodeList==null || duNodeList.size()==0) {
			return;
		}
		DataUpdateNode lastDuNode=duNodeList.get(duNodeList.size()-1);
		if(lastDuNode.getNewDbv().equals(thisV)) {
			return;
		}
		
		DataUpdateNode PreUn=null;
		
		for(DataUpdateNode duNode:duNodeList) {
			if(PreUn!=null) {
				duNode.setPreUn(PreUn);
				PreUn.setNextUn(duNode);
			}
			PreUn=duNode;
		}
		
		lastDuNode.doUpdate(thisV);;
	}

}

package com.xysoft.biz.bizModel;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

import com.xysoft.exception.XyException;

public class XyBizFactory {
	private static XyBizObjFactory defaultBizObjFactory;
	public static XyBizObjFactory getDefaultBizObjFactory() {
		return defaultBizObjFactory;
	}
	
	private static LinkedHashMap<String, String> bizObjFactoryMap;
	
	public static void InitdefaultBizObjFactory(
			boolean initdata,
			String initDataCreator,
			String testDataCreator,
			LinkedHashSet<String> bizObjInfoSet,
			LinkedHashMap<String, String> dbInfo
			) throws XyException 
	{
		defaultBizObjFactory = new XyBizObjFactory();
		defaultBizObjFactory.InitXyBizObjFactory(
				initdata,
				initDataCreator,
				testDataCreator,
				bizObjInfoSet, 
				dbInfo);
	}
	
	public static XyBizModel getDefaultBizObj(Class cls) throws XyException{
		return defaultBizObjFactory.GetBizModel(cls);
	}
}

package com.xysoft.biz.bizModel;

import java.util.LinkedHashMap;

import com.xysoft.exception.DefaultErrorCode;
import com.xysoft.exception.XyErrorCode;

public class bizModelErrorCode implements XyErrorCode {
	public static LinkedHashMap<String, String> errorCodeMap=new LinkedHashMap<String, String>();
	public static String errorCode_DbAccessClassNotFound="001001";
	{
		errorCodeMap.put(errorCode_DbAccessClassNotFound, "Cannot find the database access class.");
	}
	public static String errorCode_DbAccessClassCannotAccess="001002";
	{
		errorCodeMap.put(errorCode_DbAccessClassCannotAccess, "The database access class is inaccessible.");
	}
	public static String errorCode_DbAccessClassFailInstantiate="001003";
	{
		errorCodeMap.put(errorCode_DbAccessClassFailInstantiate, "Failed to instantiate the database access class.");
	}
	public static String errorCode_DbConnectFail="001004";
	{
		errorCodeMap.put(errorCode_DbConnectFail, "Failed to connect to the database.");
	}
	public static String errorCode_DbCreateTableFail="001005";
	{
		errorCodeMap.put(errorCode_DbCreateTableFail, "Failed to create table.");
	}
	public static String errorCode_BizClassNotFound="001006";
	{
		errorCodeMap.put(errorCode_BizClassNotFound, "Cannot find the Biz class.");
	}
	public static String errorCode_BizClassCannotAccess="001007";
	{
		errorCodeMap.put(errorCode_BizClassCannotAccess, "The Biz class is inaccessible.");
	}
	public static String errorCode_BizClassFailInstantiate="001008";
	{
		errorCodeMap.put(errorCode_BizClassFailInstantiate, "Failed to create the Biz class.");
	}
	public static String errorCode_SQLQueryFail="001009";
	{
		errorCodeMap.put(errorCode_SQLQueryFail, "SQL query execution failed.");
	}
	public static String errorCode_SQLUpdateFail="001010";
	{
		errorCodeMap.put(errorCode_SQLUpdateFail, "SQL update execution failed.");
	}
	public static String errorCode_JDBCDriverNotFound="001011";
	{
		errorCodeMap.put(errorCode_JDBCDriverNotFound, "Cannot find the JDBC driver.");
	}
	public static String errorCode_BeginTransFail="001012";
	{
		errorCodeMap.put(errorCode_BeginTransFail, "Transaction failed to begin.");
	}
	public static String errorCode_CommitTransFail="001013";
	{
		errorCodeMap.put(errorCode_CommitTransFail, "Transaction failed to commit.");
	}
	public static String errorCode_InvalidParsName="001014";
	{
		errorCodeMap.put(errorCode_InvalidParsName, "Invalid parameter name.");
	}
	public static String errorCode_DatabaseNotUpdateAble="001015";
	{
		errorCodeMap.put(errorCode_DatabaseNotUpdateAble, "The database version is incompatible with this update.");
	}
	public static String errorCode_AppStartObjextCreatFail="001016";
	{
		errorCodeMap.put(errorCode_AppStartObjextCreatFail, "Failed to load the application startup class.");
	}
	public static String errorCode_CreateNoSelectField="001017";
	{
		errorCodeMap.put(errorCode_CreateNoSelectField, "No columns specified when creating the SQL statement.");
	}
	public static String errorCode_CreateNoSelectTable="001018";
	{
		errorCodeMap.put(errorCode_CreateNoSelectTable, "No table specified when creating the SQL statement.");
	}
	
	public bizModelErrorCode(String errorcode) {
		this.errorCode=errorcode;
		this.errorDescription=errorCodeMap.get(errorcode);
	}
	
	String errorCode;
	String errorDescription;
	public String getCode() {
		// TODO Auto-generated method stub
		return errorCode;
	}

	public String getDescription() {	
		// TODO Auto-generated method stub
		return errorDescription;
	}
}

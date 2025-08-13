package com.shopping.persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

/*
 * 파일 입출력을 담당하는 유틸리티 클래스
 * Persistence Layer의 핵심 컴포넌트
 * 	- 
 */
public class FileManager {
	//data 디렉토리 경로
	private static final String DATA_DIR = "data";

	/*
	 * 파일에서 객체 리스트 읽기
	 */
	public static <T> List<T> readFromFile(String fileName) {   //<T>: "어떤 타입이든 상관없어요" (User든 Product든 뭐든지)  //List<T>: T 타입의 목록을 반환   //static: 객체 만들지 않고도 바로 쓸 수 있음 
		// 파일 경로
		String fullPath = normalizePath(fileName);
		File file = new File(fullPath);
		
		//파일이 존재하지 않는 경우
		if(!file.exists()) {
			System.out.println("파일이 존재하지 않습니다: "+fullPath);
			System.out.println("빈 리스트를 반환합니다.");
			return new ArrayList<>();
		}
		
		//파일이 비어있는 경우 (파일이 존재해도)
		if(file.length() == 0) {
			System.out.println("파일이 비어있습니다: "+fullPath);
			return new ArrayList<>();
		}
		
		//파일 읽기 : 파일이 존재하고 내용도 있는 케이스
		try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))){
			List<T> data =(List<T>) ois.readObject();
			System.out.println("파일 읽기 성공: " + fullPath +
								" ("+data.size() + "개 항목)");
			return data;
			
		} catch (IOException e) {
			//e.printStackTrace();
			System.out.println(e.getMessage());
			return new ArrayList<>();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return new ArrayList<>();
		}
		
	}

	// 파일 경로 정규화
	/* 
	 * 
	 */
	// 운영체제에 관계 없이 올바른 경로 반환
	private static String normalizePath(String fileName) {
		//이미 경로가 포함된 경우, 그대로 반환
		if(fileName.contains(File.separator) || fileName.contains("/") || fileName.contains("\\")){   //File.separator: 현재 운영체제의 구분자. 실제 경우의 수는 '\', '/' 두 개밖에 없는데 File.separator를 추가로 쓰는 경우: 개발자의 습관 - 더 안전하게 하려는 마음. 실용적으로는 뒤의 두 개만 있어도 됨. 
			return fileName;
		}
		
		//포함되지 않은 경우, data 디렉토리 경로 추가
		return DATA_DIR + File.separator + fileName;		//File.separator:윈도우에서는 "\", 맥/리눅스에서는 "\"로 자동 선택
	}
	
	// 객체 리스트를 파일에 저장
	public static <T> void writeToFile(String fileName, List<T> data) {
		// null 체크
		if(data == null) {
			System.err.println("[FileManager] 저장할 데이터가 null입니다.");
			return;
		}
		
		// 파일 경로
		String fullpath = normalizePath(fileName);
		File file = new File(fullpath);
		
		// 부모 디렉토리 확인 및 생성
		File parentDir = file.getParentFile();
		if(parentDir != null && !parentDir.exists()) {
			Boolean created = parentDir.mkdirs();		//폴더 만들기// .mkdirs():필요한 모든 상위 폴더까지 만들어줌
			if(created) {
				System.out.println("디렉토리 생성: " + parentDir.getPath());
			}
		}
		
		// 파일 저장 시도
		try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))){
			oos.writeObject(data);
			oos.flush(); // 버퍼 강제 비우기. writeObject()가 실행되면 데이터는 이미 파일에 저장. 하지만 flush를 하는 이유는 "혹시 모를 상황" 대비 (일부 시스템에서 버퍼에 남을 수 있음)
			
			System.out.println("파일 저장 성공: "+fullpath+"("+data.size()+"개 항목)");
		} catch (IOException e) {
			//e.printStackTrace();
			System.err.println("파일 저장 실패 " +fullpath);
			System.out.println(" 오류 내용: "+e.getMessage());
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
	
	
}















// 
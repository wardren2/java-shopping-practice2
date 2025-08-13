package com.shopping.repository;

import java.util.List;

import com.shopping.model.User;
import com.shopping.persistence.FileManager;
import com.shopping.util.Constants;

/* 
 * 사용자 데이터 접근을 담당하는 Repository 클래스
 * CRUD 기능 제공
 */
public class UserRepository {
	
	//파일명 상수
	private static final String FILE_NAME = Constants.USER_DATA_FILE;
	
	//사용자 저장
	public User save(User user) {
		
		// 기존 사용자 목록 조회
		List<User> users = FileManager.readFromFile(FILE_NAME);
		
		// 새 사용자 추가
		users.add(user);
		
		// 파일에 저장
		FileManager.writeToFile(FILE_NAME, users);
		
		return user;
		
	}

	public boolean existsById(String id) {
		
		return findById(id) != null;			// * findById에서 
												//   사용자 목록에 없는 경우
												//   null값를 반환하는데 
												//   null != null 이 아니므로 
												//   existsById에서 false를 반환
												//   그 외에는 true를 반환
												
												// * findById에서 findFirst를 쓴 이유 : 효율성과 간결함 때문
												//   중복 ID는 원래 없어야 함.
												//   그런데 혹시라도 파일에 중복된 게 있어도, 첫 번째 것만 가져오면 되니까
												//   어차피 existsById()에서는 "있냐, 없냐"만 보면 되기 때문.
	}

	// ID로 사용자 조회
	private User findById(String id) {
		List<User> users = FileManager.readFromFile(FILE_NAME);		//  파일을 열어서 거기에 저장된 모든 사용자 목록을 리스트로 불러옴
		
		return users.stream()										// 리스트를 흐름으로 만들어서 데이터를 한 줄씩 처리할 수 있게 함
				.filter(u -> u.getId().equals(id))					// u는 users에서 객체 하나를 부르는 임의로 지정한 이름(지금 정했다!)
				.findFirst()			// 있으면 첫번째것을 리턴
				.orElse(null);			// 없으면 null을 리턴
	}
}


// 
package soas.library.util;

import java.util.List;

public final class Roles {
	public static final String OWNER = "OWNER";
	public static final String ADMIN = "ADMIN";
	public static final String USER = "USER";

	public static final List<String> ALL = List.of(OWNER, ADMIN, USER);

	private Roles() {
	}

	public static boolean isValid(String role) {
		return role != null && ALL.contains(role);
	}
}

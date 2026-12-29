package soas.util.security;

import java.util.Arrays;

import soas.util.exceptions.ForbiddenActionException;
import soas.util.exceptions.MissingUserContextException;

public final class AccessGuard {
	private AccessGuard() {
	}

	public static void requireRole(String requesterRole, String... allowedRoles) {
		if (requesterRole == null || requesterRole.isBlank()) {
			throw new MissingUserContextException(
					"Zahtev ne sadrzi ulogu korisnika - potrebno je prijaviti se (preko API Gateway-a)");
		}
		boolean allowed = Arrays.asList(allowedRoles).contains(requesterRole);
		if (!allowed) {
			throw new ForbiddenActionException("Korisnik sa ulogom " + requesterRole
					+ " nema pristup ovoj funkcionalnosti (dozvoljeno za: " + String.join(", ", allowedRoles) + ")");
		}
	}

	public static String requireEmail(String requesterEmail) {
		if (requesterEmail == null || requesterEmail.isBlank()) {
			throw new MissingUserContextException(
					"Zahtev ne sadrzi email korisnika - potrebno je prijaviti se (preko API Gateway-a)");
		}
		return requesterEmail.trim().toLowerCase();
	}
}

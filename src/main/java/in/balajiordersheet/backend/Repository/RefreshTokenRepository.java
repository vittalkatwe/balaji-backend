package in.balajiordersheet.backend.Repository;

import in.balajiordersheet.backend.Entity.AppUser;
import in.balajiordersheet.backend.Entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByUserAndRevokedFalse(AppUser user);

    void deleteByUser(AppUser user);
}
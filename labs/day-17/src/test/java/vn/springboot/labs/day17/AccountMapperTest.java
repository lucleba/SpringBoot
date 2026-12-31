package vn.springboot.labs.day17;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class AccountMapperTest {
    @Test
    void mapsOnlyPublicFields() {
        var mapper = Mappers.getMapper(AccountMapper.class);
        var dto = mapper.toPublic(new Account("alice", "alice@example.test", "secret-hash"));

        assertThat(dto).isEqualTo(new PublicAccount("alice", "alice@example.test"));
        assertThat(dto.toString()).doesNotContain("secret-hash");
    }
}

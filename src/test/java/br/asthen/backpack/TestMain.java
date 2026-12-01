package br.asthen.backpack;

import br.asthen.backpack.core.Backpacks;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Tests for the backpack storage (core). The Paper layer is not covered here. */
public final class TestMain {
    private static int ok;
    private static int fail;

    static void check(String name, boolean cond) {
        if (cond) ok++;
        else {
            fail++;
            System.out.println("FALHOU: " + name);
        }
    }

    public static void main(String[] args) throws Exception {
        Path f = Files.createTempDirectory("asthenbackpack-test").resolve("backpacks.json");
        Backpacks b = new Backpacks(f);
        UUID u = UUID.randomUUID(), other = UUID.randomUUID();
        check("sem mochila", !b.owns(u) && b.size(u) == 0 && b.data(u).isEmpty());
        check("setData sem mochila recusado", !b.setData(u, "xx") && !b.owns(u));
        check("concede", b.grant(u, 27, 1L) == Backpacks.Grant.GRANTED && b.owns(u) && b.size(u) == 27);
        check("segunda concessao recusada", b.grant(u, 54, 2L) == Backpacks.Grant.ALREADY_OWNED && b.size(u) == 27);
        check("uma por conta", !b.owns(other) && b.grant(other, 9, 3L) == Backpacks.Grant.GRANTED && b.count() == 2);
        check("salva conteudo", b.setData(u, "QUJD") && b.data(u).equals("QUJD") && b.data(other).isEmpty());
        Backpacks again = new Backpacks(f);
        check("persiste", again.owns(u) && again.data(u).equals("QUJD") && again.size(u) == 27 && again.size(other) == 9);
        check("segunda concessao recusada apos reinicio", again.grant(u, 27, 4L) == Backpacks.Grant.ALREADY_OWNED && again.data(u).equals("QUJD"));
        check("limite de tamanho", Backpacks.clamp(0) == 9 && Backpacks.clamp(10) == 18 && Backpacks.clamp(27) == 27 && Backpacks.clamp(500) == 54);
        check("esvazia", again.setData(u, "") && again.data(u).isEmpty());
        System.out.println(ok + " ok, " + fail + " falhas");
        if (fail > 0) System.exit(1);
    }
}

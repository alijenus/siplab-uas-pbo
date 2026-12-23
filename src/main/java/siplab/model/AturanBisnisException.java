package siplab.model;

/** Dilempar saat permintaan melanggar aturan bisnis, misalnya melebihi batas pinjam. */
public class AturanBisnisException extends RuntimeException {
    public AturanBisnisException(String pesan) {
        super(pesan);
    }
}

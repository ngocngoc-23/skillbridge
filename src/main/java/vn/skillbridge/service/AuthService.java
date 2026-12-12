package vn.skillbridge.service;

import java.security.SecureRandom;
import vn.skillbridge.dao.AccountDAO;
import vn.skillbridge.model.Account;
import vn.skillbridge.util.MailUtil;
import vn.skillbridge.util.PasswordUtil;
import vn.skillbridge.util.ValidationUtil;

public class AuthService {
    private final AccountDAO dao = new AccountDAO();
    private static final SecureRandom RND = new SecureRandom();

    public static class AuthException extends Exception { public AuthException(String m) { super(m); } }

    /** Dang ky: kiem tra du lieu, tao tai khoan PENDING, gui OTP. Tra ve email da chuan hoa. */
    public String register(String fullName, String email, String pw, String pw2, boolean terms) throws Exception {
        fullName = ValidationUtil.trim(fullName); email = ValidationUtil.trim(email).toLowerCase();
        if (fullName.length() < 2 || fullName.length() > 100) throw new AuthException("Họ và tên phải từ 2 đến 100 ký tự.");
        if (!ValidationUtil.isEmail(email)) throw new AuthException("Email không hợp lệ.");
        if (!ValidationUtil.isStrongPassword(pw)) throw new AuthException("Mật khẩu tối thiểu 8 ký tự, gồm chữ hoa, chữ thường và số.");
        if (!pw.equals(pw2)) throw new AuthException("Mật khẩu xác nhận không khớp.");
        if (!terms) throw new AuthException("Bạn cần đồng ý với điều khoản sử dụng.");
        Account existing = dao.findByEmail(email);
        if (existing != null) {
            if ("PENDING".equals(existing.getStatus())) {   // cho phep dang ky lai khi chua kich hoat
                dao.deleteAccount(existing.getId());
            } else throw new AuthException("Email này đã được đăng ký.");
        }
        int id = dao.createCandidateAccount(email, PasswordUtil.hash(pw), fullName);
        sendNewOtp(id, email);
        return email;
    }
    /** Tao + luu (da bam) + gui OTP. Neu gui loi thi nem AuthException de giao dien cho phep gui lai. */
    public void sendNewOtp(int accountId, String email) throws Exception {
        String code = String.format("%06d", RND.nextInt(1_000_000));
        dao.saveToken(accountId, PasswordUtil.hash(code), MailUtil.otpTtlMinutes());
        try { MailUtil.sendOtp(email, code); }
        catch (Exception e) { e.printStackTrace(); throw new AuthException("Không gửi được email xác thực. Vui lòng thử gửi lại mã."); }
    }
    public void resendOtp(String email) throws Exception {
        Account a = dao.findByEmail(email);
        if (a == null || !"PENDING".equals(a.getStatus())) throw new AuthException("Tài khoản không ở trạng thái chờ kích hoạt.");
        sendNewOtp(a.getId(), email);
    }
    public void verifyOtp(String email, String code) throws Exception {
        Account a = dao.findByEmail(email);
        if (a == null || !"PENDING".equals(a.getStatus())) throw new AuthException("Tài khoản không ở trạng thái chờ kích hoạt.");
        Object[] t = dao.findActiveToken(a.getId());
        if (t == null) throw new AuthException("Chưa có mã xác thực. Hãy bấm gửi lại mã.");
        int tokenId = (Integer) t[0]; int attempts = (Integer) t[2]; boolean expired = (Integer) t[3] == 1;
        if (expired) throw new AuthException("Mã đã hết hạn. Hãy bấm gửi lại mã.");
        if (attempts >= MailUtil.otpMaxAttempts()) throw new AuthException("Bạn nhập sai quá nhiều lần. Hãy bấm gửi lại mã.");
        if (!PasswordUtil.check(ValidationUtil.trim(code), (String) t[1])) {
            dao.addAttempt(tokenId);
            throw new AuthException("Mã xác thực không đúng.");
        }
        dao.markTokenUsed(tokenId);
        dao.setStatus(a.getId(), "ACTIVE");
    }

    /** Gửi OTP đặt lại mật khẩu. Không tiết lộ email có tồn tại hay không. */
    public void requestPasswordReset(String email) throws Exception {
        email = ValidationUtil.trim(email).toLowerCase();
        if (!ValidationUtil.isEmail(email)) throw new AuthException("Email không hợp lệ.");
        Account a = dao.findByEmail(email);
        if (a == null || !"ACTIVE".equals(a.getStatus())) return;
        sendNewOtp(a.getId(), email);
    }

    /** Kiểm tra OTP và cập nhật mật khẩu mới bằng BCrypt. */
    public void resetPassword(String email, String code, String newPassword, String confirm) throws Exception {
        email = ValidationUtil.trim(email).toLowerCase();
        if (!ValidationUtil.isStrongPassword(newPassword)) throw new AuthException("Mật khẩu tối thiểu 8 ký tự, gồm chữ hoa, chữ thường và số.");
        if (!newPassword.equals(confirm)) throw new AuthException("Mật khẩu xác nhận không khớp.");
        Account a = dao.findByEmail(email);
        if (a == null || !"ACTIVE".equals(a.getStatus())) throw new AuthException("Yêu cầu đặt lại mật khẩu không hợp lệ hoặc đã hết hạn.");
        Object[] t = dao.findActiveToken(a.getId());
        if (t == null) throw new AuthException("Mã xác thực không tồn tại hoặc đã được sử dụng. Hãy yêu cầu mã mới.");
        int tokenId = (Integer)t[0], attempts = (Integer)t[2];
        boolean expired = (Integer)t[3] == 1;
        if (expired) throw new AuthException("Mã xác thực đã hết hạn. Hãy yêu cầu mã mới.");
        if (attempts >= MailUtil.otpMaxAttempts()) throw new AuthException("Bạn đã nhập sai quá số lần cho phép. Hãy yêu cầu mã mới.");
        if (!PasswordUtil.check(ValidationUtil.trim(code), (String)t[1])) {
            dao.addAttempt(tokenId);
            throw new AuthException("Mã xác thực không đúng.");
        }
        dao.setPasswordHash(a.getId(), PasswordUtil.hash(newPassword));
        dao.markTokenUsed(tokenId);
    }

    /** Dang nhap. Thong bao loi chung chung de khong lo email nao ton tai. */
    public Account login(String email, String pw) throws Exception {
        email = ValidationUtil.trim(email).toLowerCase();
        Account a = dao.findByEmail(email);
        if (a == null || !PasswordUtil.check(pw, a.getPasswordHash())) throw new AuthException("Email hoặc mật khẩu không đúng.");
        if ("LOCKED".equals(a.getStatus())) throw new AuthException("Tài khoản đã bị khóa. Vui lòng liên hệ quản trị viên.");
        if ("PENDING".equals(a.getStatus())) throw new PendingException(email);
        return a;
    }
    public static class PendingException extends AuthException {
        public final String email;
        public PendingException(String email) { super("Tài khoản chưa được kích hoạt. Hãy nhập mã xác thực đã gửi qua email."); this.email = email; }
    }
}

package giaodiennguoidung;
  import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
public class GiaoDienNguoiDung extends JFrame {
    private JTextField NhapTinNhan;
    private JTextArea khungHienThiChat;
    private JButton nutGui;
    private PrintWriter luongGhi;     
    private BufferedReader luongDoc;  
    private String tenNguoiDung;
    public GiaoDienNguoiDung() {
        super("Ứng Dụng Chat Việt Nam");
        khungHienThiChat = new JTextArea(20, 50);
        khungHienThiChat.setEditable(false);
        khungHienThiChat.setLineWrap(true);
        khungHienThiChat.setFont(new Font("Arial", Font.PLAIN, 14));
        NhapTinNhan = new JTextField(40);
        NhapTinNhan.setFont(new Font("Arial", Font.PLAIN, 14));
        nutGui = new JButton("Gửi Tin");
        nutGui.setBackground(Color.GREEN);
        JPanel panelDuoi = new JPanel(new BorderLayout());
        panelDuoi.add(NhapTinNhan, BorderLayout.CENTER);
        panelDuoi.add(nutGui, BorderLayout.EAST);
        this.add(new JScrollPane(khungHienThiChat), BorderLayout.CENTER);
        this.add(panelDuoi, BorderLayout.SOUTH);
        ActionListener suKienGui = e -> thucHienGuiTin();
        NhapTinNhan.addActionListener(suKienGui);
        nutGui.addActionListener(suKienGui);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.pack();
        this.setLocationRelativeTo(null);
    }
    private void thucHienGuiTin() {
        String noiDung = NhapTinNhan.getText();
        if (noiDung != null && !noiDung.trim().isEmpty()) {
            // Gửi theo định dạng: "Tên: Nội dung"
            luongGhi.println(tenNguoiDung + ": " + noiDung);
            NhapTinNhan.setText(""); // Xóa ô nhập sau khi gửi
        }
    }
    public void batDauKetNoi() {
        tenNguoiDung = JOptionPane.showInputDialog(this, "Bạn tên là gì?", "Đăng nhập", JOptionPane.QUESTION_MESSAGE);
        if (tenNguoiDung == null || tenNguoiDung.trim().isEmpty()) {
            tenNguoiDung = "Người lạ";
        }
        this.setTitle("Chat - " + tenNguoiDung);
        try {
            Socket socket = new Socket("localhost", 01);
            luongDoc = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            luongGhi = new PrintWriter(socket.getOutputStream(), true);
            new Thread(() -> {
                try {
                    String tinNhanDen;
                    while ((tinNhanDen = luongDoc.readLine()) != null) {
                        String tinNhanCuoi = tinNhanDen;
                        SwingUtilities.invokeLater(() -> {
                            khungHienThiChat.append(tinNhanCuoi + "\n");
                            khungHienThiChat.setCaretPosition(khungHienThiChat.getDocument().getLength());
                        });
                    }
                } catch (IOException e) {
                    khungHienThiChat.append("Đã mất kết nối với máy chủ.\n");
                }
            }).start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: Chưa bật Server hoặc sai cổng!", "Lỗi Kết Nối", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }
    public static void main(String[] args) {
        GiaoDienNguoiDung app = new GiaoDienNguoiDung();
        app.setVisible(true);
        app.batDauKetNoi();
    }
}  


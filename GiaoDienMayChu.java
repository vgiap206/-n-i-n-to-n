package giaodienmaychu;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;
public class GiaoDienMayChu extends JFrame {
    private JTextArea khungNhatKy; 
    private JButton nutKhoiDong;   
    private ServerSocket congKetNoiServer;
    private boolean dangChay = false;
    private static Set<PrintWriter> danhSachNguoiNhan = new HashSet<>();

    public GiaoDienMayChu() {
        super("Màn Hình Quản Lý Server"); 
        khungNhatKy = new JTextArea(20, 50);
        khungNhatKy.setEditable(false); 
        khungNhatKy.setFont(new Font("Monospaced", Font.PLAIN, 14)); 
        JScrollPane thanhCuon = new JScrollPane(khungNhatKy);
        nutKhoiDong = new JButton("BẬT SERVER NGAY");
        nutKhoiDong.setFont(new Font("Arial", Font.BOLD, 16));
        nutKhoiDong.setBackground(Color.BLUE);
        nutKhoiDong.setForeground(Color.WHITE);
        this.add(thanhCuon, BorderLayout.CENTER);
        this.add(nutKhoiDong, BorderLayout.SOUTH);
        nutKhoiDong.addActionListener(e -> {
            if (!dangChay) {
                batDauServer();
            }
        });
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.pack();
        this.setLocationRelativeTo(null);
    }
    private void batDauServer() {
        new Thread(() -> {
            try {
                congKetNoiServer = new ServerSocket(01);
                dangChay = true;
                ghiNhatKy("Server đã khởi động tại cổng 01...\n");
                nutKhoiDong.setEnabled(false);
                nutKhoiDong.setText("Server Đang Chạy...");

                while (true) {
                    Socket ketNoiMoi = congKetNoiServer.accept();
                    ghiNhatKy("Có người vừa kết nối: " + ketNoiMoi.getInetAddress() + "\n");   
                    new XuLyNguoiDung(ketNoiMoi).start();
                }
            } catch (IOException ex) {
                ghiNhatKy("Lỗi Server: " + ex.getMessage() + "\n");
            }
        }).start();
    }
    public void ghiNhatKy(String noiDung) {
        SwingUtilities.invokeLater(() -> khungNhatKy.append(noiDung));
    }
    private class XuLyNguoiDung extends Thread {
        private Socket socket;
        private PrintWriter luongGhi; // Gửi đi
        private BufferedReader luongDoc; // Đọc về
        public XuLyNguoiDung(Socket socket) {
            this.socket = socket;
        }
        public void run() {
            try {
                luongDoc = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                luongGhi = new PrintWriter(socket.getOutputStream(), true);

                // Thêm người này vào danh sách nhận tin
                synchronized (danhSachNguoiNhan) {
                    danhSachNguoiNhan.add(luongGhi);
                }
                String tinNhan;
                while ((tinNhan = luongDoc.readLine()) != null) {
                    ghiNhatKy("Nhận được: " + tinNhan + "\n");
                    guiChoTatCa(tinNhan);
                }
            } catch (IOException e) {
                ghiNhatKy("Một người dùng đã thoát.\n");
            } finally {
                if (luongGhi != null) {
                    synchronized (danhSachNguoiNhan) {
                        danhSachNguoiNhan.remove(luongGhi);
                    }
                }
                try { socket.close(); } catch (IOException e) {}
            }
        }
    }
    private void guiChoTatCa(String tinNhan) {
        for (PrintWriter nguoiNhan : danhSachNguoiNhan) {
            nguoiNhan.println(tinNhan);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GiaoDienMayChu().setVisible(true));
    }
}

    

    


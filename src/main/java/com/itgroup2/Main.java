package com.itgroup2;

import com.itgroup2.bean.Book;
import com.itgroup2.bean.Loan;
import com.itgroup2.dao.DataManager;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        DataManager dm = new DataManager();
        System.out.println("도서관 관리 시작");

        while (true) {
            System.out.println("\n=== 메뉴 ===");
            System.out.println("1. 도서 등록");
            System.out.println("2. 도서 현황 조회");
            System.out.println("3. 도서 대출");
            System.out.println("4. 대출 현황(미반납) 조회");
            System.out.println("5. 도서 반납");
            System.out.println("6. 연체 조회");
            System.out.println("0. 종료");
            System.out.print("> ");
            String menu = sc.nextLine().trim();

            try {
                switch (menu) {
                    case "1": addBook(dm); break;
                    case "2": listBooks(dm); break;
                    case "3": loanBook(dm); break;
                    case "4": listActive(dm); break;
                    case "5": returnBook(dm); break;
                    case "6": listOverdues(dm); break;
                    case "0": System.out.println("종료"); return;
                    default: System.out.println("메뉴 번호를 다시 선택하세요.");
                }

            } catch (IllegalArgumentException e) {
//                System.out.println("입력 오류: " + e.getMessage());
                System.out.println("입력 오류 : ");
            } catch (Exception e) {
                System.out.println("처리 중 오류: " + e.getMessage());
            }
        }
    }

    private static void addBook(DataManager dm) throws Exception {
        System.out.print("제목: "); String title = sc.nextLine();
        System.out.print("저자(선택): "); String author = sc.nextLine();
        System.out.print("출판사(선택): "); String publisher = sc.nextLine();
        System.out.print("재고(기본 1): "); String s = sc.nextLine();
        int stock = s.isEmpty() ? 1 : Integer.parseInt(s);
        int id = dm.addBook(title, emptyToNull(author), emptyToNull(publisher), stock);
        System.out.println("등록 완료: book_id=" + id);
    }

    private static void listBooks(DataManager dm) throws Exception {
        List<Book> list = dm.listBooks();
        System.out.println("[도서 목록]");
        for (Book b : list) System.out.println(b);
    }

    private static void loanBook(DataManager dm) throws Exception {
        System.out.print("book_id: "); int bookId = Integer.parseInt(sc.nextLine());
        System.out.print("대출자: "); String name = sc.nextLine();
        System.out.print("대여일(YYYY-MM-DD): "); LocalDate ld = LocalDate.parse(sc.nextLine());
        System.out.print("반납예정(YYYY-MM-DD): "); LocalDate dd = LocalDate.parse(sc.nextLine());
        if (dd.isBefore(ld)) { System.out.println("반납예정일은 대여일 이후여야 합니다."); return; }
        int loanId = dm.loanBook(bookId, name, Date.valueOf(ld), Date.valueOf(dd));
        System.out.println("대출 완료: loan_id=" + loanId);
    }

    private static void listActive(DataManager dm) throws Exception {
        List<Loan> list = dm.listActiveLoans();
        System.out.println("[미반납 목록]");
        for (Loan l : list) {
            System.out.printf("#%d | book_id=%d | %s | 대여:%s | 예정:%s%n",
                    l.getLoanId(), l.getBookId(), l.getMemberName(), l.getLoanDate(), l.getDueDate());
        }
    }

    private static void returnBook(DataManager dm) throws Exception {
        System.out.print("loan_id: "); int loanId = Integer.parseInt(sc.nextLine());
        boolean ok = dm.returnBook(loanId);
        System.out.println(ok ? "반납 완료" : "해당 건 없음/이미 반납됨");
    }

    private static void listOverdues(DataManager dm) throws Exception {
        List<Loan> list = dm.listOverdues();
        System.out.println("[연체 목록]");
        for (Loan l : list) {
            System.out.printf("[연체] #%d | book_id=%d | %s | 대여:%s | 예정:%s%n",
                    l.getLoanId(), l.getBookId(), l.getMemberName(), l.getLoanDate(), l.getDueDate());
        }
    }

    private static String emptyToNull(String s) { return (s==null || s.trim().isEmpty()) ? null : s.trim(); }
}

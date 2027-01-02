package org.classicbudget.patch;

import java.util.*;
import java.math.BigDecimal;

/** One numeric report snapshot for CSV and printable HTML. No networking or automatic exports. */
final class ReportExport {
    private static String tr(String en,String pl){return PlusLang.tr(en,pl);}
    static String amount(long cents){return BigDecimal.valueOf(cents,2).toPlainString();}
    static List<String> cells(String... values){return Arrays.asList(values);}
    static List<List<String>> rows(ReportData data,ReportData.Filter f,String report,boolean trends){
        List<List<String>> out=new ArrayList<List<String>>();
        out.add(cells(tr("Budget","Budżet"),data.budgetName()));out.add(cells(tr("Period","Okres"),f.first,f.last));
        if("income".equals(report)){
            ReportTable model=new ReportTable(data,f);List<String> header=new ArrayList<String>();header.add(tr("Category / source","Kategoria / źródło"));header.addAll(model.months);header.add(tr("Average","Średnio"));header.add(tr("Total","Razem"));out.add(header);
            // Same row order as the on-screen table: Income, sources, Expenses, groups with categories, Net.
            add(out,model.income);for(ReportTable.Row source:model.income.children)add(out,source);
            add(out,model.expenses);
            for(ReportTable.Row g:model.groups){add(out,g);for(ReportTable.Row sub:g.children)add(out,sub);}
            add(out,model.net);
        }else if("networth".equals(report)||("category".equals(report)&&trends)){
            boolean worth="networth".equals(report);List<ReportData.Month> months=data.monthly(f);
            if(worth){out.add(cells(tr("Month","Miesiąc"),tr("Assets","Aktywa"),tr("Debts","Długi"),tr("Net worth","Majątek netto")));for(ReportData.Month m:months)out.add(cells(m.month,amount(m.assets),amount(-m.debts),amount(m.net())));}
            else{
                Set<String> groups=new LinkedHashSet<String>();for(ReportData.Month m:months)groups.addAll(m.groups.keySet());
                List<String> header=new ArrayList<String>();header.add(tr("Month","Miesiąc"));for(String g:groups)header.add(ReportTable.localized(g));header.add(tr("Total","Razem"));out.add(header);
                for(ReportData.Month m:months){List<String> row=new ArrayList<String>();row.add(m.month);for(String g:groups)row.add(amount(m.groups.containsKey(g)?m.groups.get(g):0));row.add(amount(m.spending));out.add(row);}
            }
        }else{
            out.add(cells(tr("Group","Grupa"),tr("Category / payee / device","Kategoria / płatnik / urządzenie"),tr("Net spending","Wydatki netto")));
            List<ReportData.Group> groups="payee".equals(report)?data.byPayee(f):"person".equals(report)?data.byDevice(f):data.byCategory(f);
            for(ReportData.Group g:groups){String name=ReportTable.localized(g.name);out.add(cells(name,"",amount(g.amount)));for(ReportData.Group child:g.children)out.add(cells(name,ReportTable.localized(child.name),amount(child.amount)));}
        }
        return out;
    }
    static void add(List<List<String>> out,ReportTable.Row r){List<String> row=new ArrayList<String>();row.add(r.name);for(long n:r.amounts)row.add(amount(n));row.add(amount(r.average()));row.add(amount(r.total()));out.add(row);}
    /** CSV cell; text a spreadsheet could run as a formula (=,+,@,-,TAB,CR first) gets a leading apostrophe. Plain numbers stay numbers. */
    static String quote(String value,boolean comma){
        String v=value==null?"":value;
        boolean number=v.matches("-?[0-9]+(\\.[0-9]+)?");
        if(!number&&!v.isEmpty()&&"=+-@\t\r".indexOf(v.charAt(0))>=0)v="'"+v;
        if(number&&comma)v=v.replace('.',',');
        return "\""+v.replace("\"","\"\"")+"\"";
    }
    /** Spreadsheets read numbers as their region writes them: where that is a decimal comma, a semicolon divides the columns. */
    static String csv(List<List<String>> rows){return csv(rows,java.text.DecimalFormatSymbols.getInstance().getDecimalSeparator()==',');}
    static String csv(List<List<String>> rows,boolean comma){StringBuilder b=new StringBuilder("\ufeff");for(List<String> row:rows){for(int i=0;i<row.size();i++){if(i>0)b.append(comma?';':',');b.append(quote(row.get(i),comma));}b.append("\r\n");}return b.toString();}
    /** A report that waits for its place to be chosen; the saved state of a screen holds only about 1 MB. */
    static boolean keep(java.io.File file,String csv){
        java.io.File folder=file.getParentFile();if(!folder.isDirectory()&&!folder.mkdirs())return false;
        try(java.io.FileOutputStream out=new java.io.FileOutputStream(file)){out.write(csv.getBytes("UTF-8"));return true;}
        catch(java.io.IOException full){file.delete();return false;}
    }
    static String kept(java.io.File file){
        byte[] all=new byte[(int)file.length()];
        try(java.io.DataInputStream in=new java.io.DataInputStream(new java.io.FileInputStream(file))){in.readFully(all);return new String(all,"UTF-8");}
        catch(java.io.IOException gone){return null;}
    }
    static String escape(String v){return v.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");}
    static String html(List<List<String>> rows){StringBuilder b=new StringBuilder("<html><head><meta charset='utf-8'><style>body{font:12px sans-serif}table{border-collapse:collapse}td{padding:6px;border:1px solid #ccc;text-align:right}td:first-child{text-align:left}tr:nth-child(odd){background:#f2f5f6}@page{size:landscape}</style></head><body><h1>YNAB Classic Plus</h1><table>");for(List<String> row:rows){b.append("<tr>");for(String cell:row)b.append("<td>").append(escape(cell)).append("</td>");b.append("</tr>");}return b.append("</table></body></html>").toString();}
}

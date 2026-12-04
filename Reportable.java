// ============================================ //
//              REPORTABLE INTERFACE            // 
// ============================================ //
// anything that can go in a report
public interface Reportable {
    // converts to a report line
    String toReportLine();
    // converts to a CSV line
    String toCsvLine();
}




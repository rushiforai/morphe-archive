package db

import (
	"bytes"
	"context"
	"database/sql"
	"database/sql/driver"
	"encoding/base64"
	"encoding/json"
	"errors"
	"fmt"
	"io"
	"net/http"
	"strconv"
	"strings"
	"time"
)

func init() {
	RegisterDriver("libsql", openLibSQL)
}

func openLibSQL(opts DriverOptions) (*sql.DB, error) {
	endpoint, err := libsqlPipelineURL(opts.URL)
	if err != nil {
		return nil, err
	}
	if opts.Token == "" {
		return nil, errors.New("libsql driver requires a database token")
	}

	connector := &libsqlConnector{
		endpoint: endpoint,
		token:    opts.Token,
		client:   &http.Client{Timeout: 30 * time.Second},
	}
	db := sql.OpenDB(connector)
	db.SetMaxOpenConns(4)
	db.SetMaxIdleConns(2)
	db.SetConnMaxLifetime(5 * time.Minute)
	return db, nil
}

func libsqlPipelineURL(raw string) (string, error) {
	u := strings.TrimRight(strings.TrimSpace(raw), "/")
	if u == "" {
		return "", errors.New("libsql driver requires a database URL")
	}
	if strings.HasPrefix(u, "libsql://") {
		u = "https://" + strings.TrimPrefix(u, "libsql://")
	}
	if !strings.HasPrefix(u, "https://") && !strings.HasPrefix(u, "http://") {
		return "", fmt.Errorf("libsql driver: unsupported URL scheme in %q", raw)
	}
	if !strings.HasSuffix(u, "/v2/pipeline") {
		u += "/v2/pipeline"
	}
	return u, nil
}

type libsqlConnector struct {
	endpoint string
	token    string
	client   *http.Client
}

func (c *libsqlConnector) Connect(context.Context) (driver.Conn, error) {
	return &libsqlConn{
		endpoint: c.endpoint,
		token:    c.token,
		client:   c.client,
	}, nil
}

func (c *libsqlConnector) Driver() driver.Driver { return nil }

type libsqlConn struct {
	endpoint string
	token    string
	client   *http.Client
	baton    string
	inTx     bool
}

type hranaStmt struct {
	SQL  string           `json:"sql"`
	Args []map[string]any `json:"args,omitempty"`
}

type hranaRequest struct {
	Type string     `json:"type"`
	Stmt *hranaStmt `json:"stmt,omitempty"`
}

type hranaPayload struct {
	Baton    string         `json:"baton,omitempty"`
	Requests []hranaRequest `json:"requests"`
}

type hranaCell struct {
	Type   string          `json:"type"`
	Value  json.RawMessage `json:"value"`
	Base64 string          `json:"base64"`
}

type hranaCol struct {
	Name string `json:"name"`
}

type hranaExecResult struct {
	Cols             []hranaCol    `json:"cols"`
	Rows             [][]hranaCell `json:"rows"`
	AffectedRowCount int64         `json:"affected_row_count"`
	LastInsertRowID  *string       `json:"last_insert_rowid"`
}

type hranaResponseItem struct {
	Type     string `json:"type"`
	Response *struct {
		Type   string          `json:"type"`
		Result hranaExecResult `json:"result"`
	} `json:"response"`
	Error *struct {
		Message string `json:"message"`
		Code    string `json:"code"`
	} `json:"error"`
}

type hranaResponse struct {
	Baton   string              `json:"baton"`
	Results []hranaResponseItem `json:"results"`
}

func (c *libsqlConn) send(ctx context.Context, stmt *hranaStmt, closeStream bool) (*hranaExecResult, error) {
	reqs := []hranaRequest{}
	if stmt != nil {
		reqs = append(reqs, hranaRequest{Type: "execute", Stmt: stmt})
	}
	if closeStream {
		reqs = append(reqs, hranaRequest{Type: "close"})
	}
	payload := hranaPayload{
		Baton:    c.baton,
		Requests: reqs,
	}
	body, err := json.Marshal(payload)
	if err != nil {
		return nil, err
	}

	req, err := http.NewRequestWithContext(ctx, http.MethodPost, c.endpoint, bytes.NewReader(body))
	if err != nil {
		return nil, err
	}
	req.Header.Set("Authorization", "Bearer "+c.token)
	req.Header.Set("Content-Type", "application/json")

	resp, err := c.client.Do(req)
	if err != nil {
		return nil, err
	}
	defer resp.Body.Close()

	respBytes, err := io.ReadAll(resp.Body)
	if err != nil {
		return nil, err
	}
	if resp.StatusCode >= 400 {
		return nil, fmt.Errorf("libsql http %d: %s", resp.StatusCode, strings.TrimSpace(string(respBytes)))
	}

	var parsed hranaResponse
	if err := json.Unmarshal(respBytes, &parsed); err != nil {
		return nil, fmt.Errorf("libsql decode response: %w", err)
	}
	if closeStream {
		c.baton = ""
	} else {
		c.baton = parsed.Baton
	}

	for _, item := range parsed.Results {
		if item.Type == "error" && item.Error != nil {
			return nil, fmt.Errorf("libsql: %s", item.Error.Message)
		}
	}
	if stmt != nil && len(parsed.Results) > 0 && parsed.Results[0].Response != nil {
		res := parsed.Results[0].Response.Result
		return &res, nil
	}
	return nil, nil
}

func encodeArg(v any) (map[string]any, error) {
	switch x := v.(type) {
	case nil:
		return map[string]any{"type": "null"}, nil
	case int64:
		return map[string]any{"type": "integer", "value": strconv.FormatInt(x, 10)}, nil
	case int:
		return map[string]any{"type": "integer", "value": strconv.Itoa(x)}, nil
	case bool:
		val := "0"
		if x {
			val = "1"
		}
		return map[string]any{"type": "integer", "value": val}, nil
	case float64:
		return map[string]any{"type": "float", "value": x}, nil
	case string:
		return map[string]any{"type": "text", "value": x}, nil
	case []byte:
		return map[string]any{"type": "blob", "base64": base64.StdEncoding.EncodeToString(x)}, nil
	case time.Time:
		return map[string]any{"type": "text", "value": x.UTC().Format(time.RFC3339)}, nil
	default:
		return map[string]any{"type": "text", "value": fmt.Sprint(x)}, nil
	}
}

func (c *libsqlConn) buildStmt(query string, args []driver.NamedValue) (*hranaStmt, error) {
	encoded := make([]map[string]any, 0, len(args))
	for _, arg := range args {
		a, err := encodeArg(arg.Value)
		if err != nil {
			return nil, err
		}
		encoded = append(encoded, a)
	}
	return &hranaStmt{SQL: query, Args: encoded}, nil
}

func (c *libsqlConn) ExecContext(ctx context.Context, query string, args []driver.NamedValue) (driver.Result, error) {
	stmt, err := c.buildStmt(query, args)
	if err != nil {
		return nil, err
	}
	res, err := c.send(ctx, stmt, !c.inTx)
	if err != nil {
		return nil, err
	}
	var lastID int64
	if res != nil && res.LastInsertRowID != nil {
		lastID, _ = strconv.ParseInt(*res.LastInsertRowID, 10, 64)
	}
	var affected int64
	if res != nil {
		affected = res.AffectedRowCount
	}
	return libsqlResult{lastID: lastID, affected: affected}, nil
}

func (c *libsqlConn) QueryContext(ctx context.Context, query string, args []driver.NamedValue) (driver.Rows, error) {
	stmt, err := c.buildStmt(query, args)
	if err != nil {
		return nil, err
	}
	res, err := c.send(ctx, stmt, !c.inTx)
	if err != nil {
		return nil, err
	}
	if res == nil {
		return &libsqlRows{}, nil
	}
	cols := make([]string, len(res.Cols))
	for i, col := range res.Cols {
		cols[i] = col.Name
	}
	return &libsqlRows{cols: cols, rows: res.Rows}, nil
}

func (c *libsqlConn) Ping(ctx context.Context) error {
	_, err := c.send(ctx, &hranaStmt{SQL: "SELECT 1"}, !c.inTx)
	return err
}

func (c *libsqlConn) Prepare(string) (driver.Stmt, error) {
	return nil, errors.New("libsql: Prepare without context is not supported")
}

func (c *libsqlConn) Close() error {
	if c.baton != "" {
		_, _ = c.send(context.Background(), nil, true)
	}
	c.inTx = false
	return nil
}

func (c *libsqlConn) Begin() (driver.Tx, error) {
	return c.BeginTx(context.Background(), driver.TxOptions{})
}

func (c *libsqlConn) BeginTx(ctx context.Context, _ driver.TxOptions) (driver.Tx, error) {
	if _, err := c.send(ctx, &hranaStmt{SQL: "BEGIN"}, false); err != nil {
		return nil, err
	}
	c.inTx = true
	return &libsqlTx{conn: c}, nil
}

type libsqlTx struct {
	conn *libsqlConn
}

func (t *libsqlTx) Commit() error {
	t.conn.inTx = false
	_, err := t.conn.send(context.Background(), &hranaStmt{SQL: "COMMIT"}, true)
	return err
}

func (t *libsqlTx) Rollback() error {
	if !t.conn.inTx {
		return nil
	}
	t.conn.inTx = false
	_, err := t.conn.send(context.Background(), &hranaStmt{SQL: "ROLLBACK"}, true)
	return err
}

type libsqlResult struct {
	lastID   int64
	affected int64
}

func (r libsqlResult) LastInsertId() (int64, error) { return r.lastID, nil }
func (r libsqlResult) RowsAffected() (int64, error) { return r.affected, nil }

type libsqlRows struct {
	cols []string
	rows [][]hranaCell
	idx  int
}

func (r *libsqlRows) Columns() []string { return r.cols }
func (r *libsqlRows) Close() error      { return nil }

func (r *libsqlRows) Next(dest []driver.Value) error {
	if r.idx >= len(r.rows) {
		return io.EOF
	}
	row := r.rows[r.idx]
	r.idx++
	for i := range dest {
		if i >= len(row) {
			dest[i] = nil
			continue
		}
		v, err := decodeCell(row[i])
		if err != nil {
			return err
		}
		dest[i] = v
	}
	return nil
}

func decodeCell(cell hranaCell) (driver.Value, error) {
	switch cell.Type {
	case "null":
		return nil, nil
	case "integer":
		var s string
		if err := json.Unmarshal(cell.Value, &s); err != nil {
			var n int64
			if err2 := json.Unmarshal(cell.Value, &n); err2 != nil {
				return nil, err
			}
			return n, nil
		}
		return strconv.ParseInt(s, 10, 64)
	case "float":
		var f float64
		if err := json.Unmarshal(cell.Value, &f); err != nil {
			return nil, err
		}
		return f, nil
	case "blob":
		return base64.StdEncoding.DecodeString(cell.Base64)
	default:
		var s string
		if err := json.Unmarshal(cell.Value, &s); err != nil {
			return string(cell.Value), nil
		}
		return s, nil
	}
}

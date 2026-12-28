// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosSqlTokenizerRewriterTest.java
// Java / JUnit 4 / Dedicated SQLite lexical tokenizer & parenthesis-depth timeline rewriter tests

package app.zaxor.extension.photos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PhotosSqlTokenizerRewriterTest {

    @Test
    public void lexerPreservesQuotedStringsEscapedQuotesAndComments() {
        String sql = "SELECT 'bucket_id = 99', 'it''s ok' /* local_media.bucket_id = 1 */ FROM media -- owner_package_name IN('x')\nWHERE media.is_deleted = 0";
        List<PhotosTimelineSqlRewriter.SqlToken> tokens = PhotosTimelineSqlRewriter.tokenizeSql(sql);
        assertTrue(tokens.size() > 10);
        // Must NOT falsely treat string literal or comment mentions of bucket_id as a folder query!
        assertFalse(PhotosTimelineSqlRewriter.isFolderQuery(sql));
    }

    @Test
    public void nestedNotParenthesesAreNeverInvertedWhilePositiveOwnerInIsNeutralized() {
        String sql = "SELECT * FROM media WHERE media.is_deleted = 0 "
                + "AND NOT ((media.owner_package_name IN ('com.secret.pkg'))) "
                + "AND (local_media.owner_package_name   IN   ('com.android.screenshot') OR   media.has_local = 1)";
        Set<String> custom = new HashSet<>(Arrays.asList("777888"));
        String out = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(sql, custom);

        assertTrue(out.contains("NOT ((media.owner_package_name IN ('com.secret.pkg')))"));
        assertTrue(out.contains("0=1 AND local_media.owner_package_name   IN   ('com.android.screenshot')"));
        assertFalse(out.contains("OR   media.has_local = 1"));
    }

    @Test
    public void outerDepthZeroAnchorSkipsSubqueryIsDeletedAndPreservesCameraWhenSelected() {
        String sql = "SELECT * FROM media WHERE (SELECT COUNT(*) FROM sub WHERE media.is_deleted = 0) >= 0 "
                + "AND media.is_deleted = 0 AND local_media.in_camera_folder = 1";
        Set<String> camPlusScreenshots = new HashSet<>(Arrays.asList(
                PhotosTimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID, "555111"
        ));
        String out = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(sql, camPlusScreenshots);

        // Inner subquery media.is_deleted = 0 must NOT receive the top-level gate
        assertTrue(out.contains("(SELECT COUNT(*) FROM sub WHERE media.is_deleted = 0) >= 0"));
        // Outer depth-0 media.is_deleted = 0 MUST receive the top-level gate
        assertTrue(out.contains("AND media.is_deleted = 0 AND ((((media.canonical_media_key"));
        // Both Camera and custom bucket allowed
        assertTrue(out.contains("(local_media.in_camera_folder = 1 OR local_media.bucket_id IN (555111))"));
    }

    @Test
    public void irregularSpacingAndSqlCommentsDoNotBreakRewrites() {
        String sql = "SELECT * FROM media WHERE media.is_deleted=0 AND burst_media.bucket_id  IS  NULL "
                + "AND local_media.in_camera_folder=1 AND +media.is_hidden=0";
        String out = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(sql, Collections.singleton("444222"));
        assertTrue(out.contains("burst_media.bucket_id  IS  NULL AND ((((media.canonical_media_key"));
        assertTrue(out.contains("local_media.bucket_id IN (444222)"));
        assertTrue(out.contains("(+media.is_hidden=0 OR (EXISTS (SELECT 1 FROM local_media lm"));
    }

    @Test
    public void blocklistModeExcludesSelectedBucketsPreservesFolderQueriesAndNegatedOwnerIn() {
        String folderSql = "SELECT * FROM media JOIN local_media ON media.dedup_key = local_media.dedup_key WHERE local_media.bucket_id = 12345";
        assertEquals(folderSql, PhotosTimelineSqlRewriter.rewriteTimelineSqlBlocklist(folderSql, Collections.singleton("12345")));

        String timelineSql = "SELECT * FROM media WHERE media.is_deleted = 0 AND burst_media.bucket_id IS NULL "
                + "AND NOT (media.owner_package_name IN('com.hidden.pkg')) "
                + "AND (media.owner_package_name IN('com.android.systemui') OR media.has_local = 1) "
                + "AND local_media.in_camera_folder = 1";
        Set<String> blocked = new HashSet<>(Arrays.asList("555111", "666222"));
        String out = PhotosTimelineSqlRewriter.rewriteTimelineSqlBlocklist(timelineSql, blocked);

        assertTrue(out.contains("NOT (media.owner_package_name IN('com.hidden.pkg'))"));
        assertTrue(out.contains("0=1 AND media.owner_package_name IN('com.android.systemui')"));
        assertTrue(out.contains("burst_media.bucket_id IS NULL AND (NOT EXISTS (SELECT 1 FROM local_media lm WHERE lm.dedup_key = media.dedup_key AND lm.bucket_id IN (555111,666222)"));
        // Camera was not blocked, so camera predicate stays intact
        assertTrue(out.contains("local_media.in_camera_folder = 1"));
        assertFalse(out.contains("local_media.bucket_id NOT IN"));

        // When Camera itself IS blocked, camera predicate is narrowed with NOT IN
        String camBlockedOut = PhotosTimelineSqlRewriter.rewriteTimelineSqlBlocklist(
                timelineSql, Collections.singleton(PhotosTimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID));
        assertTrue(camBlockedOut.contains("(local_media.in_camera_folder = 1 AND local_media.bucket_id NOT IN ("
                + PhotosTimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID + "))"));
    }
}

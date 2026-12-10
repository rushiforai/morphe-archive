# Backing up settings to S3

Sync Up can send your settings backup to a bucket in S3-compatible storage and restore it from
there, on this phone or another. Pick the storage you use below, follow the steps, and then fill
in the rows under **Settings → Backup → S3 storage**.

<!-- choose: Which storage are you using? -->

## Garage

[Garage](https://garagehq.deuxfleurs.fr) is S3-compatible storage you run yourself. These steps
assume Garage is already running and that you can use its `garage` command.

1. Create a bucket for the backups:
   ```
   garage bucket create sync-backups
   ```
2. Create a key for Sync Up, and note the **Key ID** and **Secret key** it prints:
   ```
   garage key create sync-up
   ```
3. Let that key read and write the bucket, and nothing else:
   ```
   garage bucket allow --read --write sync-backups --key sync-up
   ```
4. In Sync, set:
   - **Endpoint** to the address of Garage's S3 API, such as `https://garage.example.com`. Out of the box it listens on port `3900`.
   - **Region** to the `s3_region` in your `garage.toml`, which is `garage` in Garage's own example. Garage refuses any other region, so leaving it at the default only works where that is `us-east-1`.
   - **Bucket** to `sync-backups`.
   - **Path-style addressing** on, unless you have set up `root_domain` with a wildcard DNS name.
   - **Access key ID** and **Secret access key** to the two values from step 2.
5. Tap **Test the connection**.

> [!TIP]
> Put Garage behind a reverse proxy with HTTPS. Plain `http://` works on your own network, but the
> keys and any unencrypted backup would cross it as readable text.

## Amazon S3 (untested)

1. In the AWS console, create a bucket. Note its name and its region, such as `eu-west-2`.
2. In **IAM**, create a user for Sync Up with no console access.
3. Give that user this policy, with `YOUR-BUCKET` replaced by the bucket's name. It can only
   list, read, write, and delete inside the `sync-up/` folder of that one bucket:
   ```
   {
     "Version": "2012-10-17",
     "Statement": [
       {
         "Effect": "Allow",
         "Action": "s3:ListBucket",
         "Resource": "arn:aws:s3:::YOUR-BUCKET",
         "Condition": { "StringLike": { "s3:prefix": "sync-up/*" } }
       },
       {
         "Effect": "Allow",
         "Action": ["s3:GetObject", "s3:PutObject", "s3:DeleteObject"],
         "Resource": "arn:aws:s3:::YOUR-BUCKET/sync-up/*"
       }
     ]
   }
   ```
4. Under the user's **Security credentials**, create an access key and note both halves.
5. In Sync, set:
   - **Endpoint** to `https://s3.REGION.amazonaws.com`, with your bucket's region in place of `REGION`.
   - **Region** to the bucket's region.
   - **Bucket** to the bucket's name.
   - **Path-style addressing** off.
   - **Access key ID** and **Secret access key** to the key from step 4.
6. Tap **Test the connection**.

## Cloudflare R2 (untested)

1. In the Cloudflare dashboard, open **R2** and create a bucket.
2. Note your **Account ID**, which R2's overview page shows.
3. Under **Manage API tokens**, create a token with **Object Read & Write** permission, applied to
   that one bucket only. Note the **Access Key ID** and **Secret Access Key** it shows.
4. In Sync, set:
   - **Endpoint** to `https://ACCOUNT_ID.r2.cloudflarestorage.com`, with your Account ID in place of `ACCOUNT_ID`.
   - **Region** to `auto`.
   - **Bucket** to the bucket's name.
   - **Path-style addressing** on.
   - **Access key ID** and **Secret access key** to the two values from step 3.
5. Tap **Test the connection**.

## Backblaze B2 (untested)

1. In Backblaze, create a private bucket. Its **Endpoint** is shown on the bucket's card, such as
   `s3.us-west-004.backblazeb2.com`.
2. Under **Application Keys**, add a key that is allowed access to that bucket only, with
   **Read and Write** access. Note the **keyID** and the **applicationKey**. The key is only shown
   once.
3. In Sync, set:
   - **Endpoint** to `https://` followed by the bucket's endpoint.
   - **Region** to the middle part of the endpoint, such as `us-west-004`.
   - **Bucket** to the bucket's name.
   - **Path-style addressing** on.
   - **Access key ID** to the keyID, and **Secret access key** to the applicationKey.
4. Tap **Test the connection**.

> [!WARNING]
> Your account's master application key does not work with B2's S3 API. Make a key of its own.

## Wasabi (untested)

1. In Wasabi, create a bucket and note its region, such as `us-east-1`.
2. Create a policy limited to that bucket, a user carrying it, and an access key for that user.
   Note both halves of the key.
3. In Sync, set:
   - **Endpoint** to `https://s3.REGION.wasabisys.com`, with the bucket's region in place of `REGION`.
   - **Region** to the bucket's region.
   - **Bucket** to the bucket's name.
   - **Path-style addressing** off.
   - **Access key ID** and **Secret access key** to the key from step 2.
4. Tap **Test the connection**.

## Something else (untested)

Anything that speaks the S3 API should work. You will need:

- The **endpoint** address, including `https://`.
- The **region** your provider names. Many self-hosted servers accept any value.
- A **bucket**, and a key that can list, read, write, and delete in it.
- Whether it needs **path-style addressing**. Most self-hosted storage does. If the test says it
  cannot find the endpoint, turn path-style addressing on and test again.

<!-- end -->

## Encrypting your backups

Set an **Encryption passphrase** and every backup is encrypted on your phone before it is sent,
so the storage only ever holds data nobody can read without the passphrase.

> [!IMPORTANT]
> A backup cannot be restored without its passphrase, and there is no way to recover a lost one.
> Keep it somewhere safe.

## Keeping it up to date

Turn on **Back up automatically** and then **Send automatic backups here**, and each automatic
backup is sent to the bucket as well. **How many to keep** applies to the bucket too, and only
ever removes your own account's oldest backups.

## Restoring

Tap **Restore from S3**, pick a backup, and confirm. The backup's settings are written over the
ones in use, and anything it does not mention is left alone. Then restart Sync when it asks.

Each account's backups are kept in a folder of its own. If whoever patched the app chose to, you
are only offered your own account's backups.

## Keeping the keys safe

The keys typed into Sync are kept on this phone only, never in a backup, and are never shown
again once saved. Keys given while patching are built into the app itself, so anyone with the
APK file can read them. Use a key that can only reach this one bucket, and do not share the APK.

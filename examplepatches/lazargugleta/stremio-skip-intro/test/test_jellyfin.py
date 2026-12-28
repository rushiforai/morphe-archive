import json
import unittest

from tools.jellyfin_times import client, export


class JellyfinTests(unittest.TestCase):
    def test_pagination_series_ids_specials_and_no_private_fields(self):
        def get(path, **params):
            if path == "Items":
                if params["includeItemTypes"] == "Series":
                    return dict(Items=[dict(Id="private", ProviderIds=dict(Imdb="tt123"))], TotalRecordCount=1)
                page = [
                    dict(Type="Episode", SeriesId="private", ParentIndexNumber=0, IndexNumber=1),
                    dict(Type="Movie", ProviderIds=dict(Tmdb="5678")),
                ][params["startIndex"]]
                return dict(Items=[dict(page, Id="private", RunTimeTicks=1_000_000_000)], TotalRecordCount=2)
            self.assertEqual(path, "MediaSegments/private")
            return dict(Items=[
                dict(Type="Intro", StartTicks=0, EndTicks=140_000_000),
                dict(Type="Unknown", StartTicks=0, EndTicks=140_000_000),
                dict(Type="Outro", StartTicks=750_000_000, EndTicks=1_010_000_000),
            ])

        data = list(export(get))
        self.assertEqual([v["id"] for v in data], ["tt123:0:1", "tmdb:5678"])
        self.assertNotIn("private", json.dumps(data))
        self.assertEqual([s["end"] for s in data[0]["segments"]], [14, 100])

    def test_no_credentials_over_remote_http(self):
        for url in ["http://example.org", "https://example.org/?token=abc", "https://user@example.org"]:
            with self.assertRaises(ValueError):
                client(url, "token")

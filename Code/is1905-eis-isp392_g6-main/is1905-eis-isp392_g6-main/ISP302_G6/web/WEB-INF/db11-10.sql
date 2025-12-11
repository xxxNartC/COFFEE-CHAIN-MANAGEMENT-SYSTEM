CREATE TABLE IF NOT EXISTS "UserShop" (
    "UserID" INT NOT NULL,
    "ShopID" INT NOT NULL,
    "IsPrimary" BOOLEAN DEFAULT FALSE,         -- Shop chính của user (nếu có)
    "AssignedAt" TIMESTAMP DEFAULT NOW(),
    PRIMARY KEY ("UserID", "ShopID"),
    FOREIGN KEY ("UserID") REFERENCES "User"("userid") ON DELETE CASCADE,
    FOREIGN KEY ("ShopID") REFERENCES "Shop"("shopid") ON DELETE CASCADE
);

INSERT INTO "UserShop" ("UserID", "ShopID", "IsPrimary")
SELECT "userid", "shopid", TRUE
FROM "User"
WHERE "shopid" IS NOT NULL
ON CONFLICT DO NOTHING;
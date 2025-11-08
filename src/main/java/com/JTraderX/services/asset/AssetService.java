package com.JTraderX.services.asset;

import com.JTraderX.model.Asset;
import com.JTraderX.model.Coin;
import com.JTraderX.model.User;

import java.util.List;

public interface AssetService {

    Asset createAsset(User user, Coin coin, double quantity);

    Asset getAssetById(Long assetId) throws Exception;

    Asset getAssetByUserIdAndId(String userId, Long assetId);

    List<Asset> getUsersAssets(String userId);

    Asset updateAsset(Long assetId, double quantity) throws Exception;

    Asset findAssetByUserIdAndCoinId(String userId, String coinId);

    void deleteAsset(Long assetId);

}
